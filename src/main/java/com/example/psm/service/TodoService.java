package com.example.psm.service;

import com.example.psm.dto.PriorityRecommendDto;
import com.example.psm.dto.TodoDto;

import java.time.LocalDate;
import java.util.List;

public interface TodoService {

    List<TodoDto.Response> findAllByUsername(String username);

    List<TodoDto.Response> search(String username, String keyword, LocalDate dueDate);

    TodoDto.Response findById(Long id, String username);

    TodoDto.Response create(TodoDto.CreateRequest request, String username);

    TodoDto.Response update(Long id, TodoDto.UpdateRequest request, String username);

    void delete(Long id, String username);

    void applyAiPriority(List<PriorityRecommendDto.ApplyItem> items, String username);
}
