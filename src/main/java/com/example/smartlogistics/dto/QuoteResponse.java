package com.example.smartlogistics.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record QuoteResponse(
        String quoteToken,
        BigDecimal distanceInMeters,
        BigDecimal durationInSeconds,
        BigDecimal price,
        String currency,
        LocalDateTime expiresAt
) {
}
