package org.example.quadlingo.service;

import org.example.quadlingo.User;
import org.example.quadlingo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {
    private UserRepository repository;
    private PasswordEncoder encoder;
    private UserService service;

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        encoder = mock(PasswordEncoder.class);
        service = new UserService(repository, encoder);
    }

    @Test
    void registrationStoresEncodedPasswordAndUserRole() {
        when(repository.findByEmail("student@example.com")).thenReturn(null);
        when(encoder.encode("securePass123")).thenReturn("$2a$encoded-value");
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User created = service.addUser("Student", " Student@Example.com ", "securePass123");

        assertEquals("student@example.com", created.getEmail());
        assertEquals("$2a$encoded-value", created.getPassword());
        assertEquals("USER", created.getRole());
        verify(encoder).encode("securePass123");
    }

    @Test
    void registrationRejectsDuplicateEmail() {
        when(repository.findByEmail("student@example.com")).thenReturn(new User("Existing", "student@example.com", "hash", "USER"));
        assertThrows(IllegalArgumentException.class,
                () -> service.addUser("Student", "student@example.com", "securePass123"));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void registrationRejectsShortPassword() {
        when(repository.findByEmail("student@example.com")).thenReturn(null);
        assertThrows(IllegalArgumentException.class,
                () -> service.addUser("Student", "student@example.com", "short"));
        verify(encoder, never()).encode(any());
    }

    @Test
    void registrationRejectsInvalidEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addUser("Student", "not-an-email", "securePass123"));

        verify(repository, never()).save(any(User.class));
        verify(encoder, never()).encode(any());
    }

    @Test
    void registrationRejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addUser("   ", "student@example.com", "securePass123"));

        verify(repository, never()).save(any(User.class));
        verify(encoder, never()).encode(any());
    }
}
