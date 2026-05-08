package com.company.crm.dto;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String passportSeries,
        String passportNumber,
        String pinfl,
        String address,
        LocalDateTime registeredAt,
        Long registeredById,
        String registeredByName,
        Boolean archived
) {
}
