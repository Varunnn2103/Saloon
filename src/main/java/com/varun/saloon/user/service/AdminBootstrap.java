package com.varun.saloon.user.service;

import com.varun.saloon.user.model.Role;
import com.varun.saloon.user.model.User;
import com.varun.saloon.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String username;

    @Value("${app.admin.password:}")
    private String password;

    @Value("${app.admin.email:admin@example.com}")
    private String email;

    @Value("${app.admin.phone:+10000000000}")
    private String phone;

    @Value("${app.admin.full-name:System Administrator}")
    private String fullName;

    @Override
    public void run(ApplicationArguments args) {
        if (password == null || password.isBlank()) {
            logger.warn("No default admin was created because APP_ADMIN_PASSWORD is not configured");
            return;
        }

        userRepository.findByUsername(username).ifPresentOrElse(user -> {
            if (user.getRole() != Role.ADMIN) {
                throw new IllegalStateException("Configured admin username belongs to a non-admin account");
            }
        }, () -> {
            User admin = new User();
            admin.setUsername(username);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setFullName(fullName);
            admin.setEmail(email);
            admin.setPhone(phone);
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
            logger.info("Created default administrator account '{}'", username);
        });
    }
}
