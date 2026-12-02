package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Employee data returned by the API")
public record EmployeeResponse(
        @Schema(description = "Unique employee identifier", example = "1")
        Long id,
        @Schema(example = "John Doe")
        String name,
        @Schema(example = "john@example.com")
        String email,
        @Schema(example = "Engineering")
        String department,
        @Schema(example = "50000.00")
        BigDecimal salary,
        @Schema(description = "Timestamp when the employee was created", example = "2026-12-01T10:30:00")
        LocalDateTime createdAt
) {
}
