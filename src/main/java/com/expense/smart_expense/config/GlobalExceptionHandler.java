package com.expense.smart_expense.config;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        return new ResponseEntity<>(
                "Error: " + ex.getMessage(),
                HttpStatus.BAD_REQUEST
        );
    }
}
