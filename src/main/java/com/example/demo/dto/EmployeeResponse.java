package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmployeeResponse(
        Long id,
        String name,
        String email,
        String department,
        BigDecimal salary,
        LocalDateTime createdAt
) {
}
