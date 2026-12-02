package com.example.demo.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Employee fields accepted when creating or updating an employee")
public record EmployeeRequest(
        @Schema(description = "Employee's full name", example = "John Doe", maxLength = 100)
        @NotBlank @Size(max = 100) String name,
        @Schema(description = "Unique employee email address", example = "john@example.com", maxLength = 150)
        @NotBlank @Email @Size(max = 150) String email,
        @Schema(description = "Employee's department", example = "Engineering", maxLength = 100)
        @Size(max = 100) String department,
        @Schema(description = "Annual salary; must be nonnegative and have at most two decimal places",
                example = "50000.00", minimum = "0")
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal salary
) {
}
