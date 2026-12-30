package com.securetodo.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.securetodo.backend.dto.AuthResponse;
import com.securetodo.backend.dto.LoginRequest;
import com.securetodo.backend.dto.RegisterRequest;
import com.securetodo.backend.model.Role;
import com.securetodo.backend.model.User;
import com.securetodo.backend.repository.UserRepository;
import com.securetodo.backend.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String register(RegisterRequest request) {

        String email = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered");
        }

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is too long");
        }

        User user = User.builder()
                .name(request.getName())
                .email(email)
                .password(passwordEncoder.encode(
                        request.getPassword()))
                .role(Role.USER)
                .enabled(true)
                .build();

        try {

            userRepository.save(user);

        } catch (DuplicateKeyException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered");
        }

        return "Registration successful";
    }

    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            "Invalid email or password"));

        if (request.getPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72
                || !user.isEnabled()
                || !passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials or disabled account");
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                user.getRole().name(),
                user.getName()
        );
    }
}