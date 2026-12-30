package com.securetodo.backend.service;

import com.securetodo.backend.dto.UserResponse;
import com.securetodo.backend.model.Role;
import com.securetodo.backend.model.User;
import com.securetodo.backend.repository.UserRepository;
import com.securetodo.backend.repository.TodoRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TodoRepository todoRepository;

    // Get all accounts
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Enable or disable a user account
    public UserResponse updateUserStatus(
            String id,
            boolean enabled) {

        User user = findManageableUser(id);

        user.setEnabled(enabled);

        return toResponse(userRepository.save(user));
    }

    // Delete a user account and its todos
    public void deleteUser(String id) {

        User user = findManageableUser(id);

        // Disable access before removing the account
        user.setEnabled(false);
        userRepository.save(user);

        todoRepository.deleteByUserId(id);

        userRepository.delete(user);
    }

    // Find a regular user account
    private User findManageableUser(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "User not found"));

        if (user.getRole() == Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin accounts cannot be modified");
        }

        return user;
    }

    // Convert User entity to a safe response DTO
    private UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.isEnabled()
        );
    }
}