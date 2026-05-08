package com.company.crm.dto;

import com.company.crm.enums.AdType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdvertisementResponse(
        Long id,
        AdType adType,
        BigDecimal cost,
        Integer durationDays,
        LocalDateTime startedAt,
        Long createdById,
        String createdByName
) {
}
