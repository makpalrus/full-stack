package org.example.quadlingo.config;

import org.example.quadlingo.User;
import org.example.quadlingo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${quadlingo.admin.email:}") private String email;
    @Value("${quadlingo.admin.password:}") private String password;
    public AdminBootstrap(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    @Override @Transactional public void run(String... args) {
        for (User user : users.findAll()) {
            String old = user.getPassword();
            if (old != null && !old.startsWith("$2a$") && !old.startsWith("$2b$") && !old.startsWith("$2y$")) {
                user.setPassword(encoder.encode(old));
                users.save(user);
            }
        }
        if (email == null || email.isBlank() || password == null || password.length() < 12) return;
        String normalized = email.trim().toLowerCase();
        User admin = users.findByEmail(normalized);
        if (admin == null) users.save(new User("QuadLingo Admin", normalized, encoder.encode(password), "ADMIN"));
        else if (!"ADMIN".equals(admin.getRole())) { admin.setRole("ADMIN"); users.save(admin); }
    }
}

