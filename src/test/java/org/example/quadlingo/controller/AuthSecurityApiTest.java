package org.example.quadlingo.controller;

import org.example.quadlingo.User;
import org.example.quadlingo.config.AdminBootstrap;
import org.example.quadlingo.config.DemoUsersBootstrap;
import org.example.quadlingo.config.SecurityConfig;
import org.example.quadlingo.repository.LessonRepository;
import org.example.quadlingo.repository.QuestionRepository;
import org.example.quadlingo.repository.QuizRepository;
import org.example.quadlingo.repository.UserRepository;
import org.example.quadlingo.service.LessonService;
import org.example.quadlingo.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Authentication, authorisation and API tests using the real SecurityConfig. */
@WebMvcTest(controllers = {PublicApiController.class, AdminLearningApiController.class})
@Import({SecurityConfig.class, AuthSecurityApiTest.TestAuthConfiguration.class})
class AuthSecurityApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PasswordEncoder passwordEncoder;

    @MockBean private UserService userService;
    @MockBean private LessonService lessonService;
    @MockBean private LessonRepository lessonRepository;
    @MockBean private QuizRepository quizRepository;
    @MockBean private QuestionRepository questionRepository;
    @MockBean private UserRepository userRepository;
    @MockBean private AdminBootstrap adminBootstrap;
    @MockBean private DemoUsersBootstrap demoUsersBootstrap;

    private static final String REGISTER_JSON =
            "{\"name\":\"Student\",\"email\":\"student@example.com\",\"password\":\"securePass123\"}";

    @TestConfiguration(proxyBeanMethods = false)
    static class TestAuthConfiguration {
        @Bean
        AuthenticationProvider testAuthenticationProvider(UserService userService, PasswordEncoder passwordEncoder) {
            DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
            provider.setUserDetailsService(userService);
            provider.setPasswordEncoder(passwordEncoder);
            return provider;
        }
    }

    @Test
    void passwordEncoderHashesPasswordsWithBcrypt() {
        String hash = passwordEncoder.encode("securePass123");
        assertNotEquals("securePass123", hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(passwordEncoder.matches("securePass123", hash));
        assertFalse(passwordEncoder.matches("wrongPassword", hash));
    }

    @Test
    void publicHomeEndpointIsAvailableWithoutLogin() throws Exception {
        mockMvc.perform(get("/api/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loggedIn").value(false));
    }

    @Test
    void registrationWithValidDataReturnsOk() throws Exception {
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTER_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registered").value(true));
    }

    @Test
    void registrationWithInvalidDataReturns400() throws Exception {
        when(userService.addUser(any(), any(), any()))
                .thenThrow(new IllegalArgumentException("Enter a valid email address."));
        mockMvc.perform(post("/api/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Student\",\"email\":\"not-an-email\",\"password\":\"securePass123\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrationWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON).content(REGISTER_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginWithCorrectPasswordRedirectsToDashboard() throws Exception {
        stubLoginUser("student@example.com", "securePass123", "USER");
        mockMvc.perform(post("/login").with(csrf())
                        .param("email", "student@example.com").param("password", "securePass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/learn/dashboard"));
    }

    @Test
    void loginWithWrongPasswordRedirectsToErrorPage() throws Exception {
        stubLoginUser("student@example.com", "securePass123", "USER");
        mockMvc.perform(post("/login").with(csrf())
                        .param("email", "student@example.com").param("password", "wrongPassword"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));
    }

    @Test
    @WithMockUser
    void logoutRedirectsToHomePage() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void privateApiWithoutLoginReturns401() throws Exception {
        mockMvc.perform(get("/api/admin/learning"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "student@example.com", roles = "USER")
    void adminApiAsRegularUserReturns403() throws Exception {
        mockMvc.perform(get("/api/admin/learning"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@quadlingo.local", roles = "ADMIN")
    void adminApiAsAdministratorReturns200() throws Exception {
        when(userService.getCurrentUser())
                .thenReturn(new User("Admin", "admin@quadlingo.local", "hash", "ADMIN"));
        when(userService.isAdmin()).thenReturn(true);
        when(lessonService.getAllLessons()).thenReturn(java.util.List.of());
        mockMvc.perform(get("/api/admin/learning"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessons").isArray());
    }

    @Test
    @WithMockUser(username = "admin@quadlingo.local", roles = "ADMIN")
    void adminWriteRequestWithoutCsrfTokenIsRejected() throws Exception {
        mockMvc.perform(post("/api/admin/learning/lessons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Lesson\",\"description\":\"d\",\"content\":\"c\"}"))
                .andExpect(status().isForbidden());
    }

    private void stubLoginUser(String email, String rawPassword, String role) {
        UserDetails details = org.springframework.security.core.userdetails.User.withUsername(email)
                .password(passwordEncoder.encode(rawPassword)).roles(role).build();
        when(userService.loadUserByUsername(email)).thenReturn(details);
    }
}
