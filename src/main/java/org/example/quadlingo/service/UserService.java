package org.example.quadlingo.service;

import org.example.quadlingo.User;
import org.example.quadlingo.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User addUser(String name, String email, String password) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required.");
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Enter a valid email address.");
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.findByEmail(normalizedEmail) != null) throw new IllegalArgumentException("This email is already registered.");
        if (password == null || password.length() < 8) throw new IllegalArgumentException("Password must contain at least 8 characters.");
        User user = new User(name.trim(), normalizedEmail, passwordEncoder.encode(password), "USER");
        return userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
        if (user == null) throw new UsernameNotFoundException("Account not found.");
        String role = "ADMIN".equals(user.getRole()) ? "ADMIN" : "USER";
        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail()).password(user.getPassword()).roles(role).build();
    }

    public User getCurrentUser() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) return null;
        return userRepository.findByEmail(authentication.getName());
    }

    public List<User> getAllUsers() { return userRepository.findAll(); }

    @Transactional
    public void updateUser(String name, String email) {
        User current = getCurrentUser();
        if (current == null) return;
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User existing = userRepository.findByEmail(normalizedEmail);
        if (existing != null && !existing.getId().equals(current.getId())) throw new IllegalArgumentException("This email is already used by another account.");
        current.setName(name.trim()); current.setEmail(normalizedEmail); userRepository.save(current);
        var context = org.springframework.security.core.context.SecurityContextHolder.getContext();
        var authentication = context.getAuthentication();
        if (authentication != null) {
            var updated = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                    normalizedEmail, authentication.getCredentials(), authentication.getAuthorities());
            updated.setDetails(authentication.getDetails());
            context.setAuthentication(updated);
        }
    }

    @Transactional
    public void deleteUser() {
        User current = getCurrentUser();
        if (current != null) userRepository.delete(current);
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    public boolean isAdmin() { User u = getCurrentUser(); return u != null && "ADMIN".equals(u.getRole()); }
    public boolean isUser() { User u = getCurrentUser(); return u != null && "USER".equals(u.getRole()); }
}
