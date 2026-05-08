package com.company.crm.service.impl;

import com.company.crm.dto.EmployeeRequest;
import com.company.crm.dto.EmployeeResponse;
import com.company.crm.entity.Department;
import com.company.crm.entity.Employee;
import com.company.crm.enums.Role;
import com.company.crm.exception.AccessDeniedException;
import com.company.crm.exception.DuplicatePinflException;
import com.company.crm.exception.EntityNotFoundException;
import com.company.crm.mapper.EmployeeMapper;
import com.company.crm.repository.DepartmentRepository;
import com.company.crm.repository.EmployeeRepository;
import com.company.crm.security.EmployeePrincipal;
import com.company.crm.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        if (employeeRepository.existsByPinfl(request.pinfl())) {
            throw new DuplicatePinflException("Employee pinfl already exists");
        }
        Employee employee = employeeMapper.toEntity(request);
        employee.setDepartment(department(request.departmentId()));
        employee.setPassword(passwordEncoder.encode(request.password()));
        return employeeMapper.toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = activeEmployee(id);
        String pinfl = employee.getPinfl();
        String passportSeries = employee.getPassportSeries();
        String passportNumber = employee.getPassportNumber();
        employeeMapper.updateEntity(request, employee);
        employee.setPinfl(pinfl);
        employee.setPassportSeries(passportSeries);
        employee.setPassportNumber(passportNumber);
        employee.setDepartment(department(request.departmentId()));
        employee.setPassword(passwordEncoder.encode(request.password()));
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse get(Long id) {
        ensureCanView(id);
        return employeeMapper.toResponse(activeEmployee(id));
    }

    @Override
    @Transactional
    public void archive(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));
        if (Boolean.TRUE.equals(employee.getArchived())) {
            throw new IllegalStateException("Employee is already archived");
        }
        employee.setArchived(true);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> list(Pageable pageable) {
        return employeeRepository.findAllByArchivedFalse(pageable).map(employeeMapper::toResponse);
    }

    private Department department(Long id) {
        return departmentRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
    }

    private Employee activeEmployee(Long id) {
        return employeeRepository.findByIdAndArchivedFalse(id).orElseThrow(() -> new EntityNotFoundException("Employee not found: " + id));
    }

    private void ensureCanView(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof EmployeePrincipal employeePrincipal
                && employeePrincipal.getRole() == Role.EMPLOYEE
                && !employeePrincipal.getId().equals(id)) {
            throw new AccessDeniedException("Employees can view only their own profile");
        }
    }
}
