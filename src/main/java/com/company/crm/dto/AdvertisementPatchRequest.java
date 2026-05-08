package com.company.crm.dto;

import com.company.crm.enums.AdType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdvertisementPatchRequest(
        @DecimalMin("0.0") BigDecimal cost,
        @Min(1) Integer durationDays,
        AdType adType,
        LocalDateTime startedAt,
        Long createdById
) {
}
