package com.company.crm.dto;

import java.time.LocalDate;

public record DailyCountResponse(LocalDate day, long count) {
}
