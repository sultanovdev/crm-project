package com.company.crm.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.crm.dto.CustomerRequest;
import com.company.crm.dto.CustomerResponse;
import com.company.crm.entity.Customer;
import com.company.crm.entity.Employee;
import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import com.company.crm.exception.AccessDeniedException;
import com.company.crm.exception.DuplicatePinflException;
import com.company.crm.exception.EntityNotFoundException;
import com.company.crm.mapper.CustomerMapper;
import com.company.crm.repository.CustomerRepository;
import com.company.crm.security.CurrentUser;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private CustomerMapper customerMapper;
    @Mock
    private CurrentUser currentUser;
    @InjectMocks
    private CustomerServiceImpl customerService;

    @Test
    void create_validData_savesCustomerAndSetsRegisteredAtNow() {
        CustomerRequest request = customerRequest("11111111111111");
        Employee registrar = employee(1L);
        Customer customer = customer(null, request.pinfl(), registrar);
        Customer saved = customer(1L, request.pinfl(), registrar);
        when(customerRepository.existsByPinfl(request.pinfl())).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(currentUser.employee()).thenReturn(registrar);
        when(customerRepository.save(customer)).thenReturn(saved);
        when(customerMapper.toResponse(saved)).thenReturn(customerResponse(1L, request.pinfl(), registrar));

        CustomerResponse result = customerService.create(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(customer.getRegisteredAt()).isNotNull();
        assertThat(customer.getRegisteredAt()).isBeforeOrEqualTo(LocalDateTime.now());
    }

    @Test
    void create_validData_setsRegisteredByCurrentAuthenticatedEmployee() {
        CustomerRequest request = customerRequest("11111111111111");
        Employee registrar = employee(1L);
        Customer customer = customer(null, request.pinfl(), null);
        when(customerRepository.existsByPinfl(request.pinfl())).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(currentUser.employee()).thenReturn(registrar);
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse(1L, request.pinfl(), registrar));

        customerService.create(request);

        assertThat(customer.getRegisteredBy()).isEqualTo(registrar);
    }

    @Test
    void create_duplicatePinfl_throwsDuplicatePinflException() {
        CustomerRequest request = customerRequest("11111111111111");
        when(customerRepository.existsByPinfl(request.pinfl())).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(request))
                .isInstanceOf(DuplicatePinflException.class);

        verify(customerRepository, never()).save(any());
    }

    @Test
    void create_registeredByNotFound_throwsEntityNotFoundException() {
        CustomerRequest request = customerRequest("11111111111111");
        Customer customer = customer(null, request.pinfl(), null);
        when(customerRepository.existsByPinfl(request.pinfl())).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(currentUser.employee()).thenThrow(new EntityNotFoundException("Authenticated employee not found"));

        assertThatThrownBy(() -> customerService.create(request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_allowedFields_updatesOnlyAllowedFields() {
        Employee registrar = employee(1L);
        Customer customer = customer(1L, "11111111111111", registrar);
        CustomerRequest request = customerRequest("22222222222222");
        when(customerRepository.findByIdAndArchivedFalse(1L)).thenReturn(Optional.of(customer));
        when(currentUser.employee()).thenReturn(registrar);
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse(1L, "11111111111111", registrar));

        customerService.update(1L, request);

        verify(customerMapper).updateEntity(request, customer);
        assertThat(customer.getPinfl()).isEqualTo("11111111111111");
        assertThat(customer.getPassportSeries()).isEqualTo("AB");
    }

    @Test
    void update_customerNotFound_throwsEntityNotFoundException() {
        when(customerRepository.findByIdAndArchivedFalse(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.update(1L, customerRequest("11111111111111")))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_anotherEmployeeCustomer_throwsAccessDeniedException() {
        Customer customer = customer(1L, "11111111111111", employee(2L));
        when(customerRepository.findByIdAndArchivedFalse(1L)).thenReturn(Optional.of(customer));
        when(currentUser.employee()).thenReturn(employee(1L));

        assertThatThrownBy(() -> customerService.update(1L, customerRequest("11111111111111")))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void archive_activeCustomer_setsArchivedTrue() {
        Customer customer = customer(1L, "11111111111111", employee(1L));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.archive(1L);

        assertThat(customer.getArchived()).isTrue();
        verify(customerRepository).save(customer);
    }

    @Test
    void archive_alreadyArchived_throwsIllegalStateException() {
        Customer customer = customer(1L, "11111111111111", employee(1L));
        customer.setArchived(true);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        assertThatThrownBy(() -> customerService.archive(1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void mine_registeredByCurrentUser_returnsOnlyOwnCustomers() {
        Employee registrar = employee(1L);
        Customer customer = customer(1L, "11111111111111", registrar);
        PageRequest pageable = PageRequest.of(0, 10);
        when(currentUser.employee()).thenReturn(registrar);
        when(customerRepository.findAllByRegisteredByAndArchivedFalse(registrar, pageable))
                .thenReturn(new PageImpl<>(List.of(customer), pageable, 1));
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse(1L, customer.getPinfl(), registrar));

        Page<CustomerResponse> result = customerService.mine(pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(customerRepository).findAllByRegisteredByAndArchivedFalse(registrar, pageable);
    }

    @Test
    void mine_noCustomers_returnsEmptyPage() {
        Employee registrar = employee(1L);
        PageRequest pageable = PageRequest.of(0, 10);
        when(currentUser.employee()).thenReturn(registrar);
        when(customerRepository.findAllByRegisteredByAndArchivedFalse(registrar, pageable)).thenReturn(Page.empty(pageable));

        Page<CustomerResponse> result = customerService.mine(pageable);

        assertThat(result).isEmpty();
    }

    @Test
    void list_nonArchivedCustomers_returnsAllActiveCustomers() {
        PageRequest pageable = PageRequest.of(0, 10);
        Customer customer = customer(1L, "11111111111111", employee(1L));
        when(customerRepository.findAllByArchivedFalse(pageable)).thenReturn(new PageImpl<>(List.of(customer), pageable, 1));
        when(customerMapper.toResponse(customer)).thenReturn(customerResponse(1L, customer.getPinfl(), customer.getRegisteredBy()));

        Page<CustomerResponse> result = customerService.list(pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(customerRepository).findAllByArchivedFalse(pageable);
    }

    private CustomerRequest customerRequest(String pinfl) {
        return new CustomerRequest("Aziz", "Karimov", "AB", "1234567", pinfl, "Tashkent");
    }

    private Customer customer(Long id, String pinfl, Employee registeredBy) {
        Customer customer = new Customer();
        customer.setId(id);
        customer.setFirstName("Aziz");
        customer.setLastName("Karimov");
        customer.setPassportSeries("AB");
        customer.setPassportNumber("1234567");
        customer.setPinfl(pinfl);
        customer.setAddress("Tashkent");
        customer.setRegisteredBy(registeredBy);
        customer.setRegisteredAt(LocalDateTime.now());
        customer.setArchived(false);
        return customer;
    }

    private Employee employee(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Ali");
        employee.setLastName("Valiyev");
        employee.setPinfl("1000000000000" + id);
        employee.setPosition(Position.EMPLOYEE);
        employee.setRole(Role.CUSTOMER_MANAGER);
        employee.setPassword("encoded");
        employee.setArchived(false);
        return employee;
    }

    private CustomerResponse customerResponse(Long id, String pinfl, Employee registrar) {
        return new CustomerResponse(id, "Aziz", "Karimov", "AB", "1234567", pinfl, "Tashkent",
                LocalDateTime.now(), registrar.getId(), registrar.getFirstName() + " " + registrar.getLastName(), false);
    }
}
