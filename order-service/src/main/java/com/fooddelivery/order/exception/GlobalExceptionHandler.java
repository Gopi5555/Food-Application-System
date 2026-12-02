package com.fooddelivery.order.exception;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // A called service returned 404 (user / restaurant / food does not exist)
    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, String>> notFound(FeignException.NotFound ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Referenced user, restaurant or food was not found"));
    }

    // Business-rule violations (closed restaurant, bad quantity, ...)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    // Any other Feign failure: a dependent service is down or erroring
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, String>> serviceDown(FeignException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "A dependent service is unavailable. Please try again later."));
    }
}
