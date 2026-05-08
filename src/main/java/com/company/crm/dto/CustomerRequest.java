package com.company.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CustomerRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Pattern(regexp = "^[A-Z]{2}$") String passportSeries,
        @Pattern(regexp = "^\\d{7}$") String passportNumber,
        @Pattern(regexp = "^\\d{14}$") String pinfl,
        String address
) {
}
