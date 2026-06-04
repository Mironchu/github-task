package com.pm.gittask;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.client.HttpClientErrorException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
class GitHubControllerAdvice {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFoundException(
            UserNotFoundException ex
    ) {
        HttpStatus status = HttpStatus.NOT_FOUND;

        Map<String, Object> errors = new HashMap<>();
        errors.put("status", status.value());
        errors.put("message", ex.getMessage());

        return ResponseEntity.status(status).body(errors);
    }
}
