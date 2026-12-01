package com.example.demo.controller;

import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void rejectsInvalidEmployeeAndReturnsFieldErrors() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": " ",
                                  "email": "not-an-email",
                                  "department": "Engineering",
                                  "salary": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.email").exists())
                .andExpect(jsonPath("$.fields.salary").exists());

        verifyNoInteractions(employeeService);
    }

    @Test
    void createReturnsResponseDtoInsteadOfEntity() throws Exception {
        when(employeeService.save(any(EmployeeRequest.class))).thenReturn(
                new EmployeeResponse(1L, "John Doe", "john@example.com",
                        "Engineering", new BigDecimal("50000.00"), LocalDateTime.now()));

        mockMvc.perform(post("/api/employees")
                        .contentType("application/json")
                        .content("""
                                {
                                  "name": "John Doe",
                                  "email": "john@example.com",
                                  "department": "Engineering",
                                  "salary": 50000.00
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.createdAt").exists());
    }
}
