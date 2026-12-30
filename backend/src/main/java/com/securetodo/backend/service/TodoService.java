package com.securetodo.backend.service;

import com.securetodo.backend.dto.TodoRequest;
import com.securetodo.backend.model.Todo;
import com.securetodo.backend.repository.TodoRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;

    // Get all todos belonging to the logged-in user
    public List<Todo> getTodos(String userId) {

        return todoRepository.findByUserId(userId);
    }

    // Create a new todo
    public Todo createTodo(
            String userId,
            TodoRequest request) {

        Todo todo = Todo.builder()
                .userId(userId)
                .title(request.getTitle())
                .description(request.getDescription())
                .completed(request.isCompleted())
                .build();

        return todoRepository.save(todo);
    }

    // Update an existing todo
    public Todo updateTodo(
            String id,
            String userId,
            TodoRequest request) {

        Todo todo = findOwnedTodo(id, userId);

        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(request.isCompleted());

        return todoRepository.save(todo);
    }

    // Delete a todo
    public void deleteTodo(String id, String userId) {

        Todo todo = findOwnedTodo(id, userId);

        todoRepository.delete(todo);
    }

    // Verify that the todo belongs to the logged-in user
    private Todo findOwnedTodo(String id, String userId) {

        return todoRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Todo not found"));
    }
}