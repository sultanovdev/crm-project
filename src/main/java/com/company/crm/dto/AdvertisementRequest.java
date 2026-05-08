package com.company.crm.dto;

import com.company.crm.enums.AdType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AdvertisementRequest(
        @NotNull AdType adType,
        @DecimalMin("0.0") BigDecimal cost,
        @Min(1) Integer durationDays
) {
}
