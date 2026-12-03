package com.example.smartlogistics.dto;

import com.example.smartlogistics.enums.ShipmentStatus;

public record ShipmentStatusTransitionResult(
        Long shipmentId,
        ShipmentStatus previousStatus,
        ShipmentStatus newStatus
) {
}
