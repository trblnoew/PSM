package com.example.psm.dto;

import com.example.psm.domain.Priority;
import com.example.psm.domain.Todo;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TodoDto {

    public record CreateRequest(
            String title,
            String content,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            Priority priority,
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startTime,
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endTime,
            String location
    ) {}

    public record UpdateRequest(
            String title,
            String content,
            boolean completed,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            Priority priority,
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startTime,
            @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endTime,
            String location
    ) {}

    public record Response(
            Long id,
            String title,
            String content,
            boolean completed,
            LocalDate dueDate,
            Priority priority,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String location,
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
                    todo.getStartTime(),
                    todo.getEndTime(),
                    todo.getLocation(),
                    todo.getCreatedAt(),
                    todo.getUpdatedAt()
            );
        }
    }
}
