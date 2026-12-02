package com.example.demo.controller;

import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeePageResponse;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.service.EmployeeService;
import com.example.demo.service.InvalidEmployeeQueryException;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Tag(name = "Employees", description = "Create, retrieve, update, and delete employees")
public class EmployeeController {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final List<String> SORT_FIELDS =
            List.of("id", "name", "email", "department", "salary", "createdAt");

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an employee", description = "Creates an employee from the supplied fields.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employee created",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Request validation failed")
    })
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return service.save(request);
    }

    @GetMapping
    @Operation(summary = "List employees", description = "Returns a page of employees with optional department filtering and sorting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee page returned",
                    content = @Content(schema = @Schema(implementation = EmployeePageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid pagination or sorting parameter")
    })
    public EmployeePageResponse getAll(
            @Parameter(description = "Zero-based page number", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (1-100)", example = "20")
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size,
            @Parameter(description = "Sort field", example = "id",
                    schema = @Schema(allowableValues = {"id", "name", "email", "department", "salary", "createdAt"}))
            @RequestParam(defaultValue = "id") String sortBy,
            @Parameter(description = "Sort direction", example = "asc",
                    schema = @Schema(allowableValues = {"asc", "desc"}))
            @RequestParam(defaultValue = "asc") String direction,
            @Parameter(description = "Filter by department (case-insensitive exact match)", example = "Engineering")
            @RequestParam(required = false) String department) {
        if (page < 0) {
            throw new InvalidEmployeeQueryException("page must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidEmployeeQueryException(
                    "size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new InvalidEmployeeQueryException(
                    "sortBy must be one of " + String.join(", ", SORT_FIELDS));
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException exception) {
            throw new InvalidEmployeeQueryException("direction must be asc or desc");
        }
        if (department != null) {
            department = department.trim();
            if (department.isEmpty()) {
                throw new InvalidEmployeeQueryException("department must not be blank");
            }
        }

        Page<EmployeeResponse> results = service.findAll(
                PageRequest.of(page, size, Sort.by(sortDirection, sortBy)), department);
        return new EmployeePageResponse(
                results.getContent(),
                results.getNumber(),
                results.getSize(),
                results.getTotalElements(),
                results.getTotalPages(),
                sortBy,
                sortDirection.name().toLowerCase(Locale.ROOT));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an employee", description = "Finds an employee by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee found",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "404", description = "Employee ID not found")
    })
    @Parameter(name = "id", in = ParameterIn.PATH, description = "Employee ID", example = "1")
    public EmployeeResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an employee", description = "Replaces editable fields for an existing employee.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee updated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "404", description = "Employee ID not found")
    })
    @Parameter(name = "id", in = ParameterIn.PATH, description = "Employee ID", example = "1")
    public EmployeeResponse update(@PathVariable Long id,
                                   @Valid @RequestBody EmployeeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an employee", description = "Deletes an employee by ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employee deleted"),
            @ApiResponse(responseCode = "404", description = "Employee ID not found")
    })
    @Parameter(name = "id", in = ParameterIn.PATH, description = "Employee ID", example = "1")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
