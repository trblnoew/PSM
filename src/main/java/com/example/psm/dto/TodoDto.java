package com.example.psm.dto;

import com.example.psm.domain.Priority;
import com.example.psm.domain.Todo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TodoDto {

    public record CreateRequest(String title, String content, LocalDate dueDate, Priority priority) {}

    public record UpdateRequest(String title, String content, boolean completed, LocalDate dueDate, Priority priority) {}

    public record Response(
            Long id,
            String title,
            String content,
            boolean completed,
            LocalDate dueDate,
            Priority priority,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static Response from(Todo todo) {
            return new Response(
                    todo.getId(),
                    todo.getTitle(),
                    todo.getContent(),
                    todo.getCompleted(),
                    todo.getDueDate(),
                    todo.getPriority(),
                    todo.getCreatedAt(),
                    todo.getUpdatedAt()
            );
        }
    }
}
