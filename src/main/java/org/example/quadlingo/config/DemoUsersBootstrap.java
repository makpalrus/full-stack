package org.example.quadlingo.config;

import org.example.quadlingo.User;
import org.example.quadlingo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoUsersBootstrap implements CommandLineRunner {
    private static final int DEMO_USER_COUNT = 10;

    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Value("${quadlingo.demo-users.enabled:false}")
    private boolean enabled;

    @Value("${quadlingo.demo-users.password:}")
    private String demoPassword;

    public DemoUsersBootstrap(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) return;
        if (demoPassword == null || demoPassword.length() < 12) {
            throw new IllegalStateException("Set QUADLINGO_DEMO_USERS_PASSWORD to a password of at least 12 characters, or disable demo users.");
        }

        for (int number = 1; number <= DEMO_USER_COUNT; number++) {
            String email = "learner%02d@quadlingo.local".formatted(number);
            if (users.findByEmail(email) == null) {
                users.save(new User(
                        "Demo Learner %02d".formatted(number),
                        email,
                        encoder.encode(demoPassword),
                        "USER"
                ));
            }
        }
    }
}
