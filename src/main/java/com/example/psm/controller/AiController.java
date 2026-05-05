package com.example.psm.controller;

import com.example.psm.dto.PriorityRecommendDto;
import com.example.psm.dto.ScheduleParseDto;
import com.example.psm.dto.TodoDto;
import com.example.psm.service.GeminiService;
import com.example.psm.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final GeminiService geminiService;
    private final TodoService todoService;

    @PostMapping("/parse-schedule")
    public ResponseEntity<ScheduleParseDto.ParseResponse> parseSchedule(
            @RequestBody ScheduleParseDto.ParseRequest request) {

        if (request.text() == null || request.text().isBlank()) {
            return ResponseEntity.ok(ScheduleParseDto.ParseResponse.failure("입력 텍스트가 비어 있습니다."));
        }

        String timestamp = request.currentTimestamp() != null
                ? request.currentTimestamp()
                : LocalDateTime.now().toString();

        return ResponseEntity.ok(geminiService.parseSchedule(request.text(), timestamp));
    }

    @PostMapping("/recommend-priority")
    public ResponseEntity<PriorityRecommendDto.RecommendResponse> recommendPriority(Authentication auth) {
        List<TodoDto.Response> incompleteTodos = todoService.findAllByUsername(auth.getName())
                .stream().filter(t -> !t.completed()).toList();

        if (incompleteTodos.isEmpty()) {
            return ResponseEntity.ok(PriorityRecommendDto.RecommendResponse.failure("미완료 할일이 없습니다."));
        }

        return ResponseEntity.ok(geminiService.recommendPriority(incompleteTodos, LocalDateTime.now().toString()));
    }

    @PostMapping("/apply-priority")
    public ResponseEntity<Map<String, Object>> applyPriority(
            @RequestBody PriorityRecommendDto.ApplyRequest request,
            Authentication auth) {

        todoService.applyAiPriority(request.items(), auth.getName());
        return ResponseEntity.ok(Map.of("success", true));
    }
}
