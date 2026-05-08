package com.company.crm.service;

import com.company.crm.dto.CustomerRequest;
import com.company.crm.dto.CustomerResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {
    CustomerResponse create(CustomerRequest request);

    CustomerResponse update(Long id, CustomerRequest request);

    CustomerResponse get(Long id);

    void archive(Long id);

    Page<CustomerResponse> mine(Pageable pageable);

    Page<CustomerResponse> list(Pageable pageable);
}
