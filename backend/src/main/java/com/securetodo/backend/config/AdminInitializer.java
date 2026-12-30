package com.securetodo.backend.config;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.securetodo.backend.model.Role;
import com.securetodo.backend.model.User;
import com.securetodo.backend.repository.UserRepository;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner initializeAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword) {

        return args -> {

            if (adminPassword.isBlank()) {
                return;
            }

            if (adminPassword.length() < 12 ||
                adminPassword.getBytes(
                    StandardCharsets.UTF_8).length > 72) {

                throw new IllegalArgumentException(
                        "Invalid initial admin password length");
            }

            String email = adminEmail.trim()
                    .toLowerCase(Locale.ROOT);

            if (!userRepository.existsByEmail(email)) {

                User admin = User.builder()
                        .name("Administrator")
                        .email(email)
                        .password(passwordEncoder.encode(
                                adminPassword))
                        .role(Role.ADMIN)
                        .enabled(true)
                        .build();

                userRepository.save(admin);

                System.out.println("Admin account created");
            }
        };
    }
}