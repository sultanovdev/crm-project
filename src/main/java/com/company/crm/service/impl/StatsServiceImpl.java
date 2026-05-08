package com.company.crm.service.impl;

import com.company.crm.dto.DailyCountResponse;
import com.company.crm.dto.DepartmentShareResponse;
import com.company.crm.dto.EmployeeRankingResponse;
import com.company.crm.dto.EmployeeResponse;
import com.company.crm.dto.GroupedMetricResponse;
import com.company.crm.enums.AdType;
import com.company.crm.mapper.EmployeeMapper;
import com.company.crm.repository.AdvertisementRepository;
import com.company.crm.repository.CustomerRepository;
import com.company.crm.repository.EmployeeRepository;
import com.company.crm.service.StatsService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final AdvertisementRepository advertisementRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentShareResponse> employeesByDepartment() {
        long total = employeeRepository.countActiveEmployees();
        return employeeRepository.countActiveEmployeesByDepartment().stream()
                .map(row -> new DepartmentShareResponse(
                        (String) row[0],
                        ((Number) row[1]).longValue(),
                        total == 0 ? 0 : (((Number) row[1]).doubleValue() * 100.0) / total))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> employeesByAge(Integer min, Integer max, Pageable pageable) {
        return employeeRepository.findActiveByAgeBetween(min, max, pageable).map(employeeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> allEmployees(Pageable pageable) {
        return employeeRepository.findAllByArchivedFalse(pageable).map(employeeMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal totalSalary() {
        BigDecimal total = employeeRepository.totalActiveSalary();
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    @Transactional(readOnly = true)
    public long customersDaily() {
        LocalDate today = LocalDate.now();
        return customerRepository.countByRegisteredAtBetweenAndArchivedFalse(today.atStartOfDay(), today.plusDays(1).atStartOfDay());
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeRankingResponse topRegistrar() {
        return ranking(customerRepository.topRegistrars(PageRequest.of(0, 1))).stream().findFirst().orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeRankingResponse> top3Registrars() {
        return ranking(customerRepository.topRegistrars(PageRequest.of(0, 3)));
    }

    @Override
    @Transactional(readOnly = true)
    public long customersLastMonth() {
        return customerRepository.countByRegisteredAtBetweenAndArchivedFalse(LocalDateTime.now().minusDays(30), LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public DailyCountResponse busiestCustomerDay() {
        return customerRepository.busiestDaysSince(LocalDateTime.now().minusDays(30), PageRequest.of(0, 1)).stream()
                .map(row -> new DailyCountResponse((LocalDate) row[0], ((Number) row[1]).longValue()))
                .findFirst()
                .orElse(new DailyCountResponse(null, 0));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupedMetricResponse> salesCostByType() {
        Map<String, Number> totals = advertisementRepository.costByType().stream()
                .collect(Collectors.toMap(row -> String.valueOf(row[0]), row -> (Number) row[1]));
        return Arrays.stream(AdType.values())
                .map(type -> new GroupedMetricResponse(type.name(), totals.getOrDefault(type.name(), BigDecimal.ZERO)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeRankingResponse topAdSpender() {
        return ranking(advertisementRepository.topSpenders(PageRequest.of(0, 1))).stream().findFirst().orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public long activeAdsLastMonth() {
        return advertisementRepository.countByStartedAtGreaterThanEqual(LocalDateTime.now().minusDays(30));
    }

    @Override
    @Transactional(readOnly = true)
    public long stoppedAdsLastMonth() {
        return advertisementRepository.countEndedBetween(LocalDateTime.now().minusDays(30), LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupedMetricResponse> adCountByType() {
        return advertisementRepository.countByType().stream()
                .map(row -> new GroupedMetricResponse(String.valueOf(row[0]), (Number) row[1]))
                .toList();
    }

    private List<EmployeeRankingResponse> ranking(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new EmployeeRankingResponse((Long) row[0], (String) row[1], (String) row[2], (Number) row[3]))
                .toList();
    }
}
