package com.company.crm.controller;

import com.company.crm.dto.ApiResponse;
import com.company.crm.service.StatsService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@PreAuthorize("hasRole('DIRECTOR')")
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;

    @GetMapping("/employees/by-department")
    public ApiResponse<?> employeesByDepartment() {
        return ApiResponse.ok("Employees by department", statsService.employeesByDepartment());
    }

    @GetMapping("/employees/by-age")
    public ApiResponse<?> employeesByAge(@RequestParam Integer min, @RequestParam Integer max, Pageable pageable) {
        return ApiResponse.ok("Employees by age", statsService.employeesByAge(min, max, pageable));
    }

    @GetMapping("/employees/all")
    public ApiResponse<?> allEmployees(Pageable pageable) {
        return ApiResponse.ok("Employees", statsService.allEmployees(pageable));
    }

    @GetMapping("/employees/total-salary")
    public ApiResponse<?> totalSalary() {
        return ApiResponse.ok("Total salary", Map.of("totalSalary", statsService.totalSalary()));
    }

    @GetMapping("/customers/daily")
    public ApiResponse<?> customersDaily() {
        return ApiResponse.ok("Today's customers", Map.of("count", statsService.customersDaily()));
    }

    @GetMapping("/customers/top-registrar")
    public ApiResponse<?> topRegistrar() {
        return ApiResponse.ok("Top registrar", statsService.topRegistrar());
    }

    @GetMapping("/customers/top3")
    public ApiResponse<?> top3() {
        return ApiResponse.ok("Top 3 registrars", statsService.top3Registrars());
    }

    @GetMapping("/customers/last-month")
    public ApiResponse<?> customersLastMonth() {
        return ApiResponse.ok("Customers last 30 days", Map.of("count", statsService.customersLastMonth()));
    }

    @GetMapping("/customers/busiest-day")
    public ApiResponse<?> busiestDay() {
        return ApiResponse.ok("Busiest day", statsService.busiestCustomerDay());
    }

    @GetMapping("/sales/by-type")
    public ApiResponse<?> salesByType() {
        return ApiResponse.ok("Sales cost by type", statsService.salesCostByType());
    }

    @GetMapping("/sales/top-spender")
    public ApiResponse<?> topSpender() {
        return ApiResponse.ok("Top ad spender", statsService.topAdSpender());
    }

    @GetMapping("/sales/active-last-month")
    public ApiResponse<?> activeLastMonth() {
        return ApiResponse.ok("Active ads last 30 days", Map.of("count", statsService.activeAdsLastMonth()));
    }

    @GetMapping("/sales/stopped-last-month")
    public ApiResponse<?> stoppedLastMonth() {
        return ApiResponse.ok("Stopped ads last 30 days", Map.of("count", statsService.stoppedAdsLastMonth()));
    }

    @GetMapping("/sales/count-by-type")
    public ApiResponse<?> countByType() {
        return ApiResponse.ok("Ad count by type", statsService.adCountByType());
    }
}
