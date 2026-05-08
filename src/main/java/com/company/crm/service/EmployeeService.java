package com.company.crm.service;

import com.company.crm.dto.EmployeeRequest;
import com.company.crm.dto.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {
    EmployeeResponse create(EmployeeRequest request);

    EmployeeResponse update(Long id, EmployeeRequest request);

    EmployeeResponse get(Long id);

    void archive(Long id);

    Page<EmployeeResponse> list(Pageable pageable);
}
