package com.securetodo.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.securetodo.backend.dto.TodoRequest;
import com.securetodo.backend.model.Todo;
import com.securetodo.backend.service.TodoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public List<Todo> getTodos(
            Authentication authentication) {

        String userId = authentication.getName();

        return todoService.getTodos(userId);
    }

    @PostMapping
    public ResponseEntity<Todo> createTodo(
            @Valid @RequestBody TodoRequest request,
            Authentication authentication) {

        String userId = authentication.getName();

        return ResponseEntity.status(201)
                .body(todoService.createTodo(
                        userId, request));
    }

    @PutMapping("/{id}")
    public Todo updateTodo(
            @PathVariable String id,
            @Valid @RequestBody TodoRequest request,
            Authentication authentication) {

        String userId = authentication.getName();

        return todoService.updateTodo(
                id, userId, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(
            @PathVariable String id,
            Authentication authentication) {

        String userId = authentication.getName();

        todoService.deleteTodo(id, userId);

        return ResponseEntity.noContent().build();
    }
}