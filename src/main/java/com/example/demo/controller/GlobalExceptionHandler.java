package com.example.demo.controller;

import com.example.demo.service.EmployeeNotFoundException;
import com.example.demo.service.InvalidEmployeeQueryException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmployeeNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(EmployeeNotFoundException exception) {
        return Map.of("error", exception.getMessage());
    }

    @ExceptionHandler(InvalidEmployeeQueryException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidEmployeeQuery(
            InvalidEmployeeQueryException exception) {
        return Map.of("error", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleInvalidQueryParameter(
            MethodArgumentTypeMismatchException exception) {
        return Map.of("error", "Invalid value for parameter: " + exception.getName());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new TreeMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.merge(
                        error.getField(),
                        error.getDefaultMessage(),
                        (existing, next) -> existing + "; " + next));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("error", "Validation failed");
        response.put("fields", fieldErrors);
        return ResponseEntity.badRequest().body(response);
    }
}
