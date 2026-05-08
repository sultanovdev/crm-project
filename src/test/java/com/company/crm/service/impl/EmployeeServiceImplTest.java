package com.company.crm.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.crm.dto.EmployeeRequest;
import com.company.crm.dto.EmployeeResponse;
import com.company.crm.entity.Department;
import com.company.crm.entity.Employee;
import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import com.company.crm.exception.AccessDeniedException;
import com.company.crm.exception.DuplicatePinflException;
import com.company.crm.exception.EntityNotFoundException;
import com.company.crm.mapper.EmployeeMapper;
import com.company.crm.repository.DepartmentRepository;
import com.company.crm.repository.EmployeeRepository;
import com.company.crm.security.EmployeePrincipal;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private EmployeeMapper employeeMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void create_validData_savesAndReturnsEmployee() {
        EmployeeRequest request = employeeRequest("11111111111111");
        Department department = department();
        Employee employee = employee(null, request.pinfl(), Role.HR_MANAGER);
        Employee saved = employee(1L, request.pinfl(), Role.HR_MANAGER);
        EmployeeResponse response = employeeResponse(1L, request.pinfl());
        when(employeeRepository.existsByPinfl(request.pinfl())).thenReturn(false);
        when(employeeMapper.toEntity(request)).thenReturn(employee);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(passwordEncoder.encode("secret")).thenReturn("encoded");
        when(employeeRepository.save(employee)).thenReturn(saved);
        when(employeeMapper.toResponse(saved)).thenReturn(response);

        EmployeeResponse result = employeeService.create(request);

        assertThat(result).isEqualTo(response);
        assertThat(employee.getDepartment()).isEqualTo(department);
        assertThat(employee.getPassword()).isEqualTo("encoded");
        verify(employeeRepository).save(employee);
    }

    @Test
    void create_duplicatePinfl_throwsDuplicatePinflException() {
        EmployeeRequest request = employeeRequest("11111111111111");
        when(employeeRepository.existsByPinfl(request.pinfl())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(request))
                .isInstanceOf(DuplicatePinflException.class);

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void create_departmentNotFound_throwsEntityNotFoundException() {
        EmployeeRequest request = employeeRequest("11111111111111");
        Employee employee = employee(null, request.pinfl(), Role.HR_MANAGER);
        when(employeeRepository.existsByPinfl(request.pinfl())).thenReturn(false);
        when(employeeMapper.toEntity(request)).thenReturn(employee);
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.create(request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void create_validData_encodesPasswordBeforeSaving() {
        EmployeeRequest request = employeeRequest("11111111111111");
        Employee employee = employee(null, request.pinfl(), Role.HR_MANAGER);
        Employee saved = employee(1L, request.pinfl(), Role.HR_MANAGER);
        when(employeeRepository.existsByPinfl(request.pinfl())).thenReturn(false);
        when(employeeMapper.toEntity(request)).thenReturn(employee);
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department()));
        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");
        when(employeeRepository.save(employee)).thenReturn(saved);
        when(employeeMapper.toResponse(saved)).thenReturn(employeeResponse(1L, request.pinfl()));

        employeeService.create(request);

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("encoded-secret");
    }

    @Test
    void update_allowedFields_updatesAndReturnsEmployee() {
        Employee employee = employee(1L, "11111111111111", Role.HR_MANAGER);
        EmployeeRequest request = employeeRequest("22222222222222");
        when(employeeRepository.findByIdAndArchivedFalse(1L)).thenReturn(Optional.of(employee));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department()));
        when(passwordEncoder.encode("secret")).thenReturn("encoded");
        when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse(1L, "11111111111111"));

        employeeService.update(1L, request);

        verify(employeeMapper).updateEntity(request, employee);
        assertThat(employee.getDepartment()).isNotNull();
        assertThat(employee.getPassword()).isEqualTo("encoded");
    }

    @Test
    void update_employeeNotFound_throwsEntityNotFoundException() {
        when(employeeRepository.findByIdAndArchivedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.update(99L, employeeRequest("11111111111111")))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_immutableFields_doesNotUpdatePinflOrPassportSeries() {
        Employee employee = employee(1L, "11111111111111", Role.HR_MANAGER);
        employee.setPassportSeries("AA");
        employee.setPassportNumber("1234567");
        EmployeeRequest request = employeeRequest("22222222222222");
        when(employeeRepository.findByIdAndArchivedFalse(1L)).thenReturn(Optional.of(employee));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department()));
        when(passwordEncoder.encode("secret")).thenReturn("encoded");
        when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse(1L, "11111111111111"));

        employeeService.update(1L, request);

        assertThat(employee.getPinfl()).isEqualTo("11111111111111");
        assertThat(employee.getPassportSeries()).isEqualTo("AA");
        assertThat(employee.getPassportNumber()).isEqualTo("1234567");
    }

    @Test
    void get_employeeExists_returnsEmployeeResponse() {
        Employee employee = employee(1L, "11111111111111", Role.HR_MANAGER);
        EmployeeResponse response = employeeResponse(1L, employee.getPinfl());
        when(employeeRepository.findByIdAndArchivedFalse(1L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toResponse(employee)).thenReturn(response);

        EmployeeResponse result = employeeService.get(1L);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void get_employeeNotFound_throwsEntityNotFoundException() {
        when(employeeRepository.findByIdAndArchivedFalse(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.get(1L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void get_employeeRoleRequestsAnotherProfile_throwsAccessDeniedException() {
        setAuthentication(employee(1L, "11111111111111", Role.EMPLOYEE));

        assertThatThrownBy(() -> employeeService.get(2L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void archive_activeEmployee_setsArchivedTrueAndSaves() {
        Employee employee = employee(1L, "11111111111111", Role.HR_MANAGER);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.archive(1L);

        assertThat(employee.getArchived()).isTrue();
        verify(employeeRepository).save(employee);
    }

    @Test
    void archive_employeeNotFound_throwsEntityNotFoundException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.archive(1L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void archive_alreadyArchived_throwsIllegalStateException() {
        Employee employee = employee(1L, "11111111111111", Role.HR_MANAGER);
        employee.setArchived(true);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> employeeService.archive(1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void list_activeEmployees_returnsPageWithCorrectSize() {
        PageRequest pageable = PageRequest.of(0, 10);
        Employee employee = employee(1L, "11111111111111", Role.HR_MANAGER);
        when(employeeRepository.findAllByArchivedFalse(pageable)).thenReturn(new PageImpl<>(List.of(employee), pageable, 1));
        when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse(1L, employee.getPinfl()));

        Page<EmployeeResponse> result = employeeService.list(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void list_noActiveEmployees_returnsEmptyPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(employeeRepository.findAllByArchivedFalse(pageable)).thenReturn(Page.empty(pageable));

        Page<EmployeeResponse> result = employeeService.list(pageable);

        assertThat(result).isEmpty();
    }

    private void setAuthentication(Employee employee) {
        EmployeePrincipal principal = new EmployeePrincipal(employee);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private EmployeeRequest employeeRequest(String pinfl) {
        return new EmployeeRequest("Ali", "Valiyev", "Karimovich", 30, "AB", "1234567", pinfl,
                "Uzbek", new BigDecimal("1000.00"), "Tashkent", 1L, Position.EMPLOYEE, Role.HR_MANAGER, "secret");
    }

    private Department department() {
        return new Department(1L, "HR", "Human resources");
    }

    private Employee employee(Long id, String pinfl, Role role) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Ali");
        employee.setLastName("Valiyev");
        employee.setMiddleName("Karimovich");
        employee.setAge(30);
        employee.setPassportSeries("AB");
        employee.setPassportNumber("1234567");
        employee.setPinfl(pinfl);
        employee.setSalary(new BigDecimal("1000.00"));
        employee.setDepartment(department());
        employee.setPosition(Position.EMPLOYEE);
        employee.setRole(role);
        employee.setPassword("encoded");
        employee.setArchived(false);
        employee.setCreatedAt(LocalDateTime.now());
        return employee;
    }

    private EmployeeResponse employeeResponse(Long id, String pinfl) {
        return new EmployeeResponse(id, "Ali", "Valiyev", "Karimovich", 30, "AB", "1234567", pinfl,
                "Uzbek", new BigDecimal("1000.00"), "Tashkent", 1L, "HR", Position.EMPLOYEE, Role.HR_MANAGER,
                false, LocalDateTime.now());
    }
}
