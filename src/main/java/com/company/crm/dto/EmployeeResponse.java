package com.company.crm.dto;

import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String middleName,
        Integer age,
        String passportSeries,
        String passportNumber,
        String pinfl,
        String nationality,
        BigDecimal salary,
        String address,
        Long departmentId,
        String departmentName,
        Position position,
        Role role,
        Boolean archived,
        LocalDateTime createdAt
) {
}
