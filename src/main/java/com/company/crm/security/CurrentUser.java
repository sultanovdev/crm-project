package com.company.crm.security;

import com.company.crm.entity.Employee;
import com.company.crm.exception.EntityNotFoundException;
import com.company.crm.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUser {
    private final EmployeeRepository employeeRepository;

    public Employee employee() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new EntityNotFoundException("Authenticated employee not found");
        }
        return employeeRepository.findByPinflAndArchivedFalse(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException("Authenticated employee not found"));
    }

    public Long id() {
        return employee().getId();
    }
}
