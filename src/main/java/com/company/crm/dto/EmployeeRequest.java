package com.company.crm.dto;

import com.company.crm.enums.Position;
import com.company.crm.enums.Role;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record EmployeeRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String middleName,
        @Min(18) @Max(70) Integer age,
        @Pattern(regexp = "^[A-Z]{2}$") String passportSeries,
        @Pattern(regexp = "^\\d{7}$") String passportNumber,
        @Pattern(regexp = "^\\d{14}$") String pinfl,
        String nationality,
        @DecimalMin("0.0") BigDecimal salary,
        String address,
        @NotNull Long departmentId,
        @NotNull Position position,
        @NotNull Role role,
        @NotBlank String password
) {
}
