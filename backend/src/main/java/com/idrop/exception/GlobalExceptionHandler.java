package com.idrop.exception;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AppException.class)
    ResponseEntity<Map<String, Object>> app(AppException ex) {
        return ResponseEntity.status(ex.getStatus()).body(Map.of("time", Instant.now(), "error", ex.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(Map.of("time", Instant.now(), "error", "Invalid request data"));
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, Object>> other(Exception ex) {
        return ResponseEntity.status(500).body(Map.of("time", Instant.now(), "error", ex.getMessage()));
    }
}
