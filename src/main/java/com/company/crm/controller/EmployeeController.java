package com.company.crm.controller;

import com.company.crm.dto.ApiResponse;
import com.company.crm.dto.EmployeeRequest;
import com.company.crm.dto.EmployeeResponse;
import com.company.crm.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','HR_MANAGER')")
    public ApiResponse<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        return ApiResponse.ok("Employee created", employeeService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','HR_MANAGER')")
    public ApiResponse<EmployeeResponse> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        return ApiResponse.ok("Employee updated", employeeService.update(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','HR_MANAGER','EMPLOYEE')")
    public ApiResponse<EmployeeResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Employee details", employeeService.get(id));
    }

    @DeleteMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('DIRECTOR','HR_MANAGER')")
    public ApiResponse<Void> archive(@PathVariable Long id) {
        employeeService.archive(id);
        return ApiResponse.ok("Employee archived", null);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR','HR_MANAGER')")
    public ApiResponse<Page<EmployeeResponse>> list(Pageable pageable) {
        return ApiResponse.ok("Employees", employeeService.list(pageable));
    }
}
