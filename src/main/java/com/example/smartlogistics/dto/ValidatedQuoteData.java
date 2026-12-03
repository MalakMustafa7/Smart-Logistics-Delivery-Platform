package com.example.smartlogistics.dto;


import java.math.BigDecimal;
import java.util.UUID;

public record ValidatedQuoteData(

        UUID quoteId,

        Long customerId,

        AddressRequest pickupAddress,

        AddressRequest dropoffAddress,

        String description,

        BigDecimal weight,

        BigDecimal distanceInMeters,

        BigDecimal durationInSeconds,

        BigDecimal price,

        BigDecimal ratePerKm ,

        String currency,

        String pricingVersion

) {}
