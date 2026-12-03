package com.example.smartlogistics.dto;

import java.math.BigDecimal;

public record QuoteTokenData(
        Long customerId,
        AddressRequest pickupAddress,
        AddressRequest dropoffAddress,
        String description,
        BigDecimal weight,
        BigDecimal distanceInMeters,
        BigDecimal durationInSeconds,
        BigDecimal price,
        BigDecimal ratePerKm,
        String currency,
        String pricingVersion
) {
}
