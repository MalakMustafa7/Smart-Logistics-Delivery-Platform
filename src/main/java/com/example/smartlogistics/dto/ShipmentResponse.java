package com.example.smartlogistics.dto;

import com.example.smartlogistics.domain.AddressSnapshot;

import java.math.BigDecimal;

public record ShipmentResponse(

        Long shipmentId,

        String description,

        BigDecimal weight,

        BigDecimal price,

        String currency,

        AddressSnapshot pickupAddress,

        AddressSnapshot dropoffAddress

) {
}
