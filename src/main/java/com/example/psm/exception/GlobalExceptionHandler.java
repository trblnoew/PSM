package com.example.psm.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException; // 1. 임포트 추가

import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    // 2. [추가] 크롬의 자동 요청 등으로 인한 리소스 미발견 예외 처리
    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNoResourceFound(NoResourceFoundException e, HttpServletRequest req) {
        // 에러 로그 대신 INFO나 DEBUG로 남겨서 콘솔을 깨끗하게 유지합니다.
        log.info("리소스 없음 (무시 가능): {}", req.getRequestURI());

        if (isApiRequest(req)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "errorMessage", "해당 API 경로를 찾을 수 없습니다."));
        }
        // 404 페이지가 없어서 발생하는 에러를 방지하기 위해 ResponseEntity로 리턴
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleIllegalArgument(IllegalArgumentException e,
                                        HttpServletRequest req, Model model) {
        log.warn("잘못된 요청: {}", e.getMessage());
        if (isApiRequest(req)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "errorMessage", e.getMessage()));
        }
        model.addAttribute("message", e.getMessage());
        return "error/400";
    }

    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e,
                                  HttpServletRequest req, Model model) {
        // NoResourceFoundException이 위에서 먼저 걸러지므로,
        // 여기서는 진짜 해결해야 할 심각한 서버 오류만 에러 로그가 찍힙니다.
        log.error("서버 오류: ", e);
        if (isApiRequest(req)) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("success", false, "errorMessage", "서버 내부 오류가 발생했습니다."));
        }
        model.addAttribute("message", "서버 내부 오류가 발생했습니다.");
        return "error/500";
    }

    private boolean isApiRequest(HttpServletRequest req) {
        String uri = req.getRequestURI();
        return uri != null && uri.startsWith("/api/");
    }
}