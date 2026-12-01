package com.example.demo.controller;

import com.example.demo.dto.EmployeeRequest;
import com.example.demo.dto.EmployeePageResponse;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.service.EmployeeService;
import com.example.demo.service.InvalidEmployeeQueryException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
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
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return service.save(request);
    }

    @GetMapping
    public EmployeePageResponse getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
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

        Page<EmployeeResponse> results = service.findAll(
                PageRequest.of(page, size, Sort.by(sortDirection, sortBy)));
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
    public EmployeeResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id,
                                   @Valid @RequestBody EmployeeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
