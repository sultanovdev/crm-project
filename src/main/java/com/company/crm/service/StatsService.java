package com.company.crm.service;

import com.company.crm.dto.DailyCountResponse;
import com.company.crm.dto.DepartmentShareResponse;
import com.company.crm.dto.EmployeeRankingResponse;
import com.company.crm.dto.EmployeeResponse;
import com.company.crm.dto.GroupedMetricResponse;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StatsService {
    List<DepartmentShareResponse> employeesByDepartment();

    Page<EmployeeResponse> employeesByAge(Integer min, Integer max, Pageable pageable);

    Page<EmployeeResponse> allEmployees(Pageable pageable);

    BigDecimal totalSalary();

    long customersDaily();

    EmployeeRankingResponse topRegistrar();

    List<EmployeeRankingResponse> top3Registrars();

    long customersLastMonth();

    DailyCountResponse busiestCustomerDay();

    List<GroupedMetricResponse> salesCostByType();

    EmployeeRankingResponse topAdSpender();

    long activeAdsLastMonth();

    long stoppedAdsLastMonth();

    List<GroupedMetricResponse> adCountByType();
}
