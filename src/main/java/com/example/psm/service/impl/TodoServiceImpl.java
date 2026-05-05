package com.example.psm.service.impl;

import com.example.psm.domain.Priority;
import com.example.psm.domain.Todo;
import com.example.psm.domain.User;
import com.example.psm.dto.PriorityRecommendDto;
import com.example.psm.dto.TodoDto;
import com.example.psm.repository.TodoRepository;
import com.example.psm.service.TodoService;
import com.example.psm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;
    private final UserService userService;

    private static final Comparator<Todo> TODO_SORTER = Comparator
            .comparingInt((Todo t) -> t.getPriority().getOrder())
            .thenComparing(t -> t.getDueDate() == null ? LocalDate.MAX : t.getDueDate())
            .thenComparing(Comparator.comparing(Todo::getCreatedAt).reversed());

    @Override
    public List<TodoDto.Response> findAllByUsername(String username) {
        User user = userService.findByUsername(username);
        return todoRepository.findByUser(user).stream()
                .sorted(TODO_SORTER)
                .map(TodoDto.Response::from)
                .toList();
    }

    @Override
    public List<TodoDto.Response> search(String username, String keyword, LocalDate dueDate) {
        User user = userService.findByUsername(username);
        String kw = (keyword != null && !keyword.isBlank()) ? keyword : null;
        return todoRepository.search(user, kw, dueDate).stream()
                .sorted(TODO_SORTER)
                .map(TodoDto.Response::from)
                .toList();
    }

    @Override
    public TodoDto.Response findById(Long id, String username) {
        User user = userService.findByUsername(username);
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("할일을 찾을 수 없습니다."));
        return TodoDto.Response.from(todo);
    }

    @Override
    @Transactional
    public TodoDto.Response create(TodoDto.CreateRequest request, String username) {
        User user = userService.findByUsername(username);
        Todo todo = Todo.builder()
                .title(request.title())
                .content(request.content())
                .completed(false)
                .user(user)
                .dueDate(request.dueDate())
                .priority(request.priority())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .location(request.location())
                .build();
        user.markAiDirty();
        return TodoDto.Response.from(todoRepository.save(todo));
    }

    @Override
    @Transactional
    public TodoDto.Response update(Long id, TodoDto.UpdateRequest request, String username) {
        User user = userService.findByUsername(username);
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("할일을 찾을 수 없습니다."));
        todo.update(request.title(), request.content(), request.completed(),
                request.dueDate(), request.priority(),
                request.startTime(), request.endTime(), request.location());
        user.markAiDirty();
        return TodoDto.Response.from(todo);
    }

    @Override
    @Transactional
    public void delete(Long id, String username) {
        User user = userService.findByUsername(username);
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("할일을 찾을 수 없습니다."));
        todoRepository.delete(todo);
        user.markAiDirty();
    }

    @Override
    @Transactional
    public void applyAiPriority(List<PriorityRecommendDto.ApplyItem> items, String username) {
        User user = userService.findByUsername(username);
        for (PriorityRecommendDto.ApplyItem item : items) {
            todoRepository.findByIdAndUser(item.id(), user)
                    .ifPresent(todo -> todo.updatePriority(Priority.valueOf(item.priority())));
        }
        user.clearAiDirty();
    }
}
