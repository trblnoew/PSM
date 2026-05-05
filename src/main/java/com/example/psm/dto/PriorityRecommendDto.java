package com.example.psm.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class PriorityRecommendDto {

    public record RecommendItem(
            Long id,
            @JsonProperty("recommendedPriority") String recommendedPriority,
            String reason
    ) {}

    public record RecommendResponse(boolean success, String errorMessage, List<RecommendItem> items) {
        public static RecommendResponse failure(String msg) {
            return new RecommendResponse(false, msg, null);
        }
    }

    public record ApplyRequest(List<ApplyItem> items) {}

    public record ApplyItem(Long id, String priority) {}
}