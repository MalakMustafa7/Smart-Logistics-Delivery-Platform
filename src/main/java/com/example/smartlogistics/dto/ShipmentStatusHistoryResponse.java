package com.example.smartlogistics.dto;

import com.example.smartlogistics.enums.ActorType;
import com.example.smartlogistics.enums.ShipmentStatus;

import java.time.LocalDateTime;

public record ShipmentStatusHistoryResponse(
        ShipmentStatus previousStatus,
        ShipmentStatus newStatus,
        ActorType actorType,
        LocalDateTime createdAt
) {
}
