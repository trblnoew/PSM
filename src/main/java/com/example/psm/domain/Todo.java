package com.example.psm.domain;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "todos")
@Getter
@NoArgsConstructor
public class Todo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "todos_seq")
    @SequenceGenerator(name = "todos_seq", sequenceName = "todos_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String content;

    @Column(nullable = false)
    private Boolean completed = false;

    @Column
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "PRIORITY", length = 30, nullable = false)
    private Priority priority = Priority.NONE;

    @Column
    private LocalDateTime startTime;

    @Column
    private LocalDateTime endTime;

    @Column(length = 200)
    private String location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Builder
    public Todo(String title, String content, boolean completed, User user,
                LocalDate dueDate, Priority priority,
                LocalDateTime startTime, LocalDateTime endTime, String location) {
        this.title     = title;
        this.content   = content;
        this.completed = completed;
        this.user      = user;
        this.dueDate   = dueDate;
        this.priority  = priority != null ? priority : Priority.NONE;
        this.startTime = startTime;
        this.endTime   = endTime;
        this.location  = location;
    }

    public void updatePriority(Priority priority) {
        this.priority = priority != null ? priority : Priority.NONE;
    }

    public void update(String title, String content, boolean completed,
                       LocalDate dueDate, Priority priority,
                       LocalDateTime startTime, LocalDateTime endTime, String location) {
        this.title     = title;
        this.content   = content;
        this.completed = completed;
        this.dueDate   = dueDate;
        this.priority  = priority != null ? priority : Priority.NONE;
        this.startTime = startTime;
        this.endTime   = endTime;
        this.location  = location;
    }
}
