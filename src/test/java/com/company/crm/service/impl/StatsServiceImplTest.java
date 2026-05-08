package com.company.crm.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.company.crm.dto.DepartmentShareResponse;
import com.company.crm.dto.EmployeeRankingResponse;
import com.company.crm.dto.GroupedMetricResponse;
import com.company.crm.enums.AdType;
import com.company.crm.mapper.EmployeeMapper;
import com.company.crm.repository.AdvertisementRepository;
import com.company.crm.repository.CustomerRepository;
import com.company.crm.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class StatsServiceImplTest {
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private AdvertisementRepository advertisementRepository;
    @Mock
    private EmployeeMapper employeeMapper;
    @InjectMocks
    private StatsServiceImpl statsService;

    @Test
    void employeesByDepartment_countsPresent_returnsCorrectCountAndPercentage() {
        when(employeeRepository.countActiveEmployees()).thenReturn(4L);
        when(employeeRepository.countActiveEmployeesByDepartment())
                .thenReturn(List.of(new Object[]{"HR", 1L}, new Object[]{"Sales", 3L}));

        List<DepartmentShareResponse> result = statsService.employeesByDepartment();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).count()).isEqualTo(1);
        assertThat(result.get(0).percentage()).isEqualTo(25.0);
        assertThat(result.get(1).percentage()).isEqualTo(75.0);
    }

    @Test
    void employeesByDepartment_countsPresent_percentagesSumTo100() {
        when(employeeRepository.countActiveEmployees()).thenReturn(3L);
        when(employeeRepository.countActiveEmployeesByDepartment())
                .thenReturn(List.of(new Object[]{"HR", 1L}, new Object[]{"Sales", 2L}));

        double sum = statsService.employeesByDepartment().stream()
                .mapToDouble(DepartmentShareResponse::percentage)
                .sum();

        assertThat(sum).isCloseTo(100.0, org.assertj.core.data.Offset.offset(1.0));
    }

    @Test
    void employeesByDepartment_noEmployees_returnsEmptyList() {
        when(employeeRepository.countActiveEmployees()).thenReturn(0L);
        when(employeeRepository.countActiveEmployeesByDepartment()).thenReturn(List.of());

        List<DepartmentShareResponse> result = statsService.employeesByDepartment();

        assertThat(result).isEmpty();
    }

    @Test
    void totalSalary_salaryExists_returnsCorrectBigDecimalSum() {
        when(employeeRepository.totalActiveSalary()).thenReturn(new BigDecimal("3500.50"));

        BigDecimal result = statsService.totalSalary();

        assertThat(result).isEqualByComparingTo("3500.50");
    }

    @Test
    void totalSalary_noEmployees_returnsZero() {
        when(employeeRepository.totalActiveSalary()).thenReturn(null);

        BigDecimal result = statsService.totalSalary();

        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void customersDaily_todayRange_countsOnlyRegisteredToday() {
        when(customerRepository.countByRegisteredAtBetweenAndArchivedFalse(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(7L);

        long result = statsService.customersDaily();

        assertThat(result).isEqualTo(7L);
    }

    @Test
    void topRegistrar_resultsPresent_returnsEmployeeWithHighestCustomerCount() {
        when(customerRepository.topRegistrars(PageRequest.of(0, 1)))
                .thenReturn(List.<Object[]>of(new Object[]{1L, "Ali", "Valiyev", 5L}));

        EmployeeRankingResponse result = statsService.topRegistrar();

        assertThat(result.employeeId()).isEqualTo(1L);
        assertThat(result.value()).isEqualTo(5L);
    }

    @Test
    void topRegistrar_tieResults_returnsFirstInResult() {
        when(customerRepository.topRegistrars(PageRequest.of(0, 1)))
                .thenReturn(List.<Object[]>of(new Object[]{2L, "First", "Tie", 4L}, new Object[]{3L, "Second", "Tie", 4L}));

        EmployeeRankingResponse result = statsService.topRegistrar();

        assertThat(result.employeeId()).isEqualTo(2L);
    }

    @Test
    void top3Registrars_moreThanThree_returnsExactlyThreeEmployees() {
        when(customerRepository.topRegistrars(PageRequest.of(0, 3)))
                .thenReturn(List.<Object[]>of(
                        new Object[]{1L, "A", "A", 5L},
                        new Object[]{2L, "B", "B", 4L},
                        new Object[]{3L, "C", "C", 3L}));

        List<EmployeeRankingResponse> result = statsService.top3Registrars();

        assertThat(result).hasSize(3);
    }

    @Test
    void top3Registrars_fewerThanThree_returnsAllEmployees() {
        when(customerRepository.topRegistrars(PageRequest.of(0, 3)))
                .thenReturn(List.<Object[]>of(new Object[]{1L, "A", "A", 5L}, new Object[]{2L, "B", "B", 4L}));

        List<EmployeeRankingResponse> result = statsService.top3Registrars();

        assertThat(result).hasSize(2);
    }

    @Test
    void salesCostByType_recordsExist_returnsCostsByAdType() {
        when(advertisementRepository.costByType())
                .thenReturn(List.<Object[]>of(new Object[]{AdType.INSTAGRAM_ADS, new BigDecimal("100.00")},
                        new Object[]{AdType.GOOGLE_ADS, new BigDecimal("250.00")}));

        List<GroupedMetricResponse> result = statsService.salesCostByType();

        assertThat(result).extracting(GroupedMetricResponse::group)
                .containsExactly(AdType.INSTAGRAM_ADS.name(), AdType.GOOGLE_ADS.name());
        assertThat(result.get(0).value()).isEqualTo(new BigDecimal("100.00"));
        assertThat(result.get(1).value()).isEqualTo(new BigDecimal("250.00"));
    }

    @Test
    void salesCostByType_missingType_returnsZeroForTypesWithNoRecords() {
        when(advertisementRepository.costByType())
                .thenReturn(List.<Object[]>of(new Object[]{AdType.INSTAGRAM_ADS, new BigDecimal("100.00")}));

        List<GroupedMetricResponse> result = statsService.salesCostByType();

        assertThat(result).hasSize(2);
        assertThat(result.get(1).group()).isEqualTo(AdType.GOOGLE_ADS.name());
        assertThat(result.get(1).value()).isEqualTo(BigDecimal.ZERO);
    }
}
