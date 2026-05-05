package com.example.psm.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ScheduleParseDto {

    public record ParseRequest(String text, String currentTimestamp) {}

    public record ParseResponse(
            boolean success,
            String errorMessage,
            boolean needsClarification,
            String clarificationQuestion,
            String summary,
            String start,
            String end,
            String location,
            String description,
            String dueDate
    ) {
        public static ParseResponse failure(String msg) {
            return new ParseResponse(false, msg, false, null, null, null, null, null, null, null);
        }

        public static ParseResponse clarification(String question) {
            return new ParseResponse(true, null, true, question, null, null, null, null, null, null);
        }
    }

    // Gemini REST API 응답 역직렬화
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiResponse(List<Candidate> candidates) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Candidate(Content content) {}

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Content(List<Part> parts) {}

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Part(String text) {}
    }

    // Gemini가 반환하는 JSON 파싱
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ParsedSchedule(
            String summary,
            String start,
            String end,
            String location,
            String description,
            @JsonProperty("needs_clarification")    Boolean needsClarification,
            @JsonProperty("clarification_question") String clarificationQuestion
    ) {}
}
