package com.example.psm.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

public class AiChatDto {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(List<Choice> choices) {

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Choice(Message message) {}

        @JsonIgnoreProperties(ignoreUnknown = true)
        public record Message(String role, String content) {}
    }

    public record Request(String message) {}
}
