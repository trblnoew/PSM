package com.example.psm.service.impl;

import com.example.psm.dto.PriorityRecommendDto;
import com.example.psm.dto.ScheduleParseDto;
import com.example.psm.dto.TodoDto;
import com.example.psm.service.GeminiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiServiceImpl implements GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public ScheduleParseDto.ParseResponse parseSchedule(String text, String currentTimestamp) {
        try {
            Map<String, Object> body = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", buildPrompt(text, currentTimestamp))))
                    ),
                    "generationConfig", Map.of("responseMimeType", "application/json")
            );
            return extractResult(callGeminiApi(body));
        } catch (HttpStatusCodeException e) {
            log.error("Gemini API HTTP 오류 [{}]: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return ScheduleParseDto.ParseResponse.failure("AI 파싱에 실패했습니다. 다시 시도해 주세요.");
        } catch (Exception e) {
            log.error("Gemini API 호출 실패", e);
            return ScheduleParseDto.ParseResponse.failure("AI 파싱에 실패했습니다. 다시 시도해 주세요.");
        }
    }

    @Override
    public PriorityRecommendDto.RecommendResponse recommendPriority(List<TodoDto.Response> todos, String currentTimestamp) {
        try {
            Map<String, Object> body = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", buildRecommendPrompt(todos, currentTimestamp))))
                    ),
                    "generationConfig", Map.of("responseMimeType", "application/json")
            );
            return extractRecommendResult(callGeminiApi(body));
        } catch (HttpStatusCodeException e) {
            log.error("Gemini API HTTP 오류 [{}]: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return PriorityRecommendDto.RecommendResponse.failure("AI 추천에 실패했습니다. 다시 시도해 주세요.");
        } catch (Exception e) {
            log.error("Gemini API 호출 실패", e);
            return PriorityRecommendDto.RecommendResponse.failure("AI 추천에 실패했습니다. 다시 시도해 주세요.");
        }
    }

    private ScheduleParseDto.GeminiResponse callGeminiApi(Map<String, Object> body) throws Exception {
        String url = apiUrl + "?key=" + apiKey;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            return restTemplate.exchange(url, HttpMethod.POST, entity, ScheduleParseDto.GeminiResponse.class).getBody();
        } catch (HttpServerErrorException.ServiceUnavailable e) {
            log.warn("Gemini 503 - 1.5초 후 재시도");
            Thread.sleep(1500);
            return restTemplate.exchange(url, HttpMethod.POST, entity, ScheduleParseDto.GeminiResponse.class).getBody();
        }
    }

    private String buildRecommendPrompt(List<TodoDto.Response> todos, String currentTimestamp) {
        String todoList = todos.stream()
                .map(t -> String.format(
                        "{\"id\":%d,\"title\":\"%s\",\"dueDate\":\"%s\",\"startTime\":\"%s\",\"currentPriority\":\"%s\"}",
                        t.id(),
                        t.title().replace("\"", "\\\""),
                        t.dueDate() != null ? t.dueDate() : "없음",
                        t.startTime() != null ? t.startTime() : "없음",
                        t.priority().getLabel()
                ))
                .collect(Collectors.joining(",", "[", "]"));

        return """
                현재 시각: %s

                아래 미완료 할일 목록을 분석하여 각 항목의 우선순위를 추천하세요.
                마감일, 시작 시간, 업무 제목을 종합적으로 판단하세요.

                사용 가능한 우선순위 (반드시 아래 값 중 하나만 사용):
                - IMPORTANT_URGENT: 중요하고 긴급함
                - IMPORTANT: 중요하지만 긴급하지 않음
                - URGENT: 긴급하지만 중요하지 않음
                - NONE: 해당없음

                할일 목록:
                %s

                JSON 배열로만 응답하세요 (모든 항목 포함):
                [{"id": 1, "recommendedPriority": "IMPORTANT_URGENT", "reason": "이유"}, ...]
                """.formatted(currentTimestamp, todoList);
    }

    private PriorityRecommendDto.RecommendResponse extractRecommendResult(ScheduleParseDto.GeminiResponse body) {
        try {
            if (body == null || body.candidates() == null || body.candidates().isEmpty()) {
                return PriorityRecommendDto.RecommendResponse.failure("AI 응답이 없습니다.");
            }
            String json = body.candidates().get(0).content().parts().get(0).text();
            List<PriorityRecommendDto.RecommendItem> items = objectMapper.readValue(
                    json, new TypeReference<>() {}
            );
            return new PriorityRecommendDto.RecommendResponse(true, null, items);
        } catch (Exception e) {
            log.error("Gemini 추천 응답 파싱 실패: {}", e.getMessage());
            return PriorityRecommendDto.RecommendResponse.failure("AI 응답 처리 중 오류가 발생했습니다.");
        }
    }

    private String buildPrompt(String text, String currentTimestamp) {
        return """
                현재 시각: %s

                아래 텍스트에서 일정 정보를 추출하여 지정된 JSON 형식으로만 응답하세요. JSON 외 다른 텍스트는 포함하지 마세요.

                응답 JSON 형식:
                {
                  "summary": "일정 제목 (필수)",
                  "start": "시작 일시 (ISO 8601, 예: 2026-05-06T15:00:00) 또는 null",
                  "end": "종료 일시 (ISO 8601) 또는 null",
                  "location": "장소 또는 null",
                  "description": "추가 설명 또는 null",
                  "needs_clarification": true 또는 false,
                  "clarification_question": "정보가 모호할 때 사용자에게 물어볼 질문 또는 null"
                }

                규칙:
                - 현재 시각을 기준으로 '내일', '다음 주 월요일' 같은 상대적 날짜를 계산하세요.
                - '3시'처럼 오전/오후가 불분명하면 needs_clarification을 true로 설정하세요.
                - 종료 시간이 없으면 end를 null로 설정하세요.

                입력 텍스트: %s
                """.formatted(currentTimestamp, text);
    }

    private ScheduleParseDto.ParseResponse extractResult(ScheduleParseDto.GeminiResponse body) {
        try {
            if (body == null || body.candidates() == null || body.candidates().isEmpty()) {
                return ScheduleParseDto.ParseResponse.failure("AI 응답이 없습니다.");
            }

            String json = body.candidates().get(0).content().parts().get(0).text();
            ScheduleParseDto.ParsedSchedule parsed =
                    objectMapper.readValue(json, ScheduleParseDto.ParsedSchedule.class);

            if (Boolean.TRUE.equals(parsed.needsClarification())) {
                String question = parsed.clarificationQuestion() != null
                        ? parsed.clarificationQuestion()
                        : "더 자세히 입력해 주세요.";
                return ScheduleParseDto.ParseResponse.clarification(question);
            }

            String start = parsed.start();
            String dueDate = (start != null && start.length() >= 10) ? start.substring(0, 10) : null;

            return new ScheduleParseDto.ParseResponse(
                    true, null, false, null,
                    parsed.summary(), start, parsed.end(),
                    parsed.location(), parsed.description(), dueDate
            );

        } catch (Exception e) {
            log.error("Gemini 응답 파싱 실패: {}", e.getMessage());
            return ScheduleParseDto.ParseResponse.failure("AI 응답 처리 중 오류가 발생했습니다.");
        }
    }
}
