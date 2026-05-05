package com.example.psm.service;

import com.example.psm.dto.PriorityRecommendDto;
import com.example.psm.dto.ScheduleParseDto;
import com.example.psm.dto.TodoDto;

import java.util.List;

public interface GeminiService {
    ScheduleParseDto.ParseResponse parseSchedule(String text, String currentTimestamp);
    PriorityRecommendDto.RecommendResponse recommendPriority(List<TodoDto.Response> todos, String currentTimestamp);
}
