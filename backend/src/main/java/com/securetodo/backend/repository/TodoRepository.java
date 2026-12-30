package com.securetodo.backend.repository;

import com.securetodo.backend.model.Todo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TodoRepository
        extends MongoRepository<Todo, String> {

    List<Todo> findByUserId(String userId);

    Optional<Todo> findByIdAndUserId(
            String id, String userId);

    void deleteByUserId(String userId);
}
