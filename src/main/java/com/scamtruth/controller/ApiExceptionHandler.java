package com.scamtruth.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        return body(400, "請檢查 caseId 與 text", request.getRequestURI());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> illegal(IllegalArgumentException ex, HttpServletRequest request) {
        return body(400, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ScamInputController.CaseNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> notFound(RuntimeException ex, HttpServletRequest request) {
        return body(404, ex.getMessage(), request.getRequestURI());
    }

    private Map<String, Object> body(int status, String message, String path) {
        return Map.of("timestamp", Instant.now(), "status", status, "message", message, "path", path);
    }
}
