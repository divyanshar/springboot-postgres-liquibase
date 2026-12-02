package com.example.demo.controller;

import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Test
    void listReturnsPageAndPassesSortingToService() throws Exception {
        EmployeeResponse employee = new EmployeeResponse(
                7L, "John Doe", "john@example.com", "Engineering",
                new BigDecimal("50000.00"), LocalDateTime.now());
        when(employeeService.findAll(any(Pageable.class), isNull())).thenReturn(
                new PageImpl<>(List.of(employee),
                        PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "name")), 5));

        mockMvc.perform(get("/api/employees")
                        .param("page", "1")
                        .param("size", "2")
                        .param("sortBy", "name")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(7))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.sortBy").value("name"))
                .andExpect(jsonPath("$.direction").value("desc"));

        verify(employeeService).findAll(
                eq(PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "name"))), isNull());
    }

    @Test
    void listFiltersByDepartmentIgnoringCase() throws Exception {
        EmployeeResponse employee = new EmployeeResponse(
                7L, "John Doe", "john@example.com", "Engineering",
                new BigDecimal("50000.00"), LocalDateTime.now());
        when(employeeService.findAll(any(Pageable.class), eq("Engineering"))).thenReturn(
                new PageImpl<>(List.of(employee),
                        PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id")), 1));

        mockMvc.perform(get("/api/employees").param("department", " Engineering "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].department").value("Engineering"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(employeeService).findAll(
                eq(PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"))),
                eq("Engineering"));
    }

    @Test
    void listRejectsPageSizeAboveMaximum() throws Exception {
        mockMvc.perform(get("/api/employees").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("size must be between 1 and 100"));

        verifyNoInteractions(employeeService);
    }

    @Test
    void listRejectsInvalidPageAndSortField() throws Exception {
        mockMvc.perform(get("/api/employees").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("page must be zero or greater"));

        mockMvc.perform(get("/api/employees").param("sortBy", "unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "sortBy must be one of id, name, email, department, salary, createdAt"));

        verifyNoInteractions(employeeService);
    }

    @Test
    void listRejectsBlankDepartmentFilter() throws Exception {
        mockMvc.perform(get("/api/employees").param("department", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("department must not be blank"));

        verifyNoInteractions(employeeService);
    }
}
