package com.company.crm.controller;

import com.company.crm.dto.ApiResponse;
import com.company.crm.dto.CustomerRequest;
import com.company.crm.dto.CustomerResponse;
import com.company.crm.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService customerService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER_MANAGER')")
    public ApiResponse<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return ApiResponse.ok("Customer registered", customerService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER_MANAGER')")
    public ApiResponse<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return ApiResponse.ok("Customer updated", customerService.update(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DIRECTOR','CUSTOMER_MANAGER')")
    public ApiResponse<CustomerResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Customer details", customerService.get(id));
    }

    @PutMapping("/{id}/archive")
    @PreAuthorize("hasRole('CUSTOMER_MANAGER')")
    public ApiResponse<Void> archive(@PathVariable Long id) {
        customerService.archive(id);
        return ApiResponse.ok("Customer archived", null);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER_MANAGER')")
    public ApiResponse<Page<CustomerResponse>> mine(Pageable pageable) {
        return ApiResponse.ok("My customers", customerService.mine(pageable));
    }

    @GetMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ApiResponse<Page<CustomerResponse>> list(Pageable pageable) {
        return ApiResponse.ok("Customers", customerService.list(pageable));
    }
}
