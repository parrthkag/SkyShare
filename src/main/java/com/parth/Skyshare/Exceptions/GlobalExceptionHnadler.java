package com.parth.Skyshare.Exceptions;

import com.mongodb.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHnadler {

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<?> handleDuplicateKeyException(DuplicateKeyException ex) {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "An account with this email already exists. Please use a different email.");
        data.put("status", HttpStatus.CONFLICT.value()); // Returning just the numeric code

        return ResponseEntity.status(HttpStatus.CONFLICT).body(data);
    }
}
