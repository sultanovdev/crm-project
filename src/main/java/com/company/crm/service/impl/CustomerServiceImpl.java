package com.company.crm.service.impl;

import com.company.crm.dto.CustomerRequest;
import com.company.crm.dto.CustomerResponse;
import com.company.crm.entity.Customer;
import com.company.crm.entity.Employee;
import com.company.crm.exception.AccessDeniedException;
import com.company.crm.exception.DuplicatePinflException;
import com.company.crm.exception.EntityNotFoundException;
import com.company.crm.mapper.CustomerMapper;
import com.company.crm.repository.CustomerRepository;
import com.company.crm.security.CurrentUser;
import com.company.crm.service.CustomerService;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final CurrentUser currentUser;

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (customerRepository.existsByPinfl(request.pinfl())) {
            throw new DuplicatePinflException("Customer pinfl already exists");
        }
        Customer customer = customerMapper.toEntity(request);
        customer.setRegisteredBy(currentUser.employee());
        customer.setRegisteredAt(LocalDateTime.now());
        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = activeCustomer(id);
        ensureOwner(customer);
        String pinfl = customer.getPinfl();
        String passportSeries = customer.getPassportSeries();
        String passportNumber = customer.getPassportNumber();
        if (!customer.getPinfl().equals(request.pinfl()) && customerRepository.existsByPinfl(request.pinfl())) {
            throw new DuplicatePinflException("Customer pinfl already exists");
        }
        customerMapper.updateEntity(request, customer);
        customer.setPinfl(pinfl);
        customer.setPassportSeries(passportSeries);
        customer.setPassportNumber(passportNumber);
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return customerMapper.toResponse(activeCustomer(id));
    }

    @Override
    @Transactional
    public void archive(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found: " + id));
        if (Boolean.TRUE.equals(customer.getArchived())) {
            throw new IllegalStateException("Customer is already archived");
        }
        customer.setArchived(true);
        customerRepository.save(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> mine(Pageable pageable) {
        Employee employee = currentUser.employee();
        return customerRepository.findAllByRegisteredByAndArchivedFalse(employee, pageable).map(customerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> list(Pageable pageable) {
        return customerRepository.findAllByArchivedFalse(pageable).map(customerMapper::toResponse);
    }

    private Customer activeCustomer(Long id) {
        return customerRepository.findByIdAndArchivedFalse(id).orElseThrow(() -> new EntityNotFoundException("Customer not found: " + id));
    }

    private void ensureOwner(Customer customer) {
        Employee employee = currentUser.employee();
        if (customer.getRegisteredBy() != null && !customer.getRegisteredBy().getId().equals(employee.getId())) {
            throw new AccessDeniedException("Customer managers can update only their own customers");
        }
    }
}
