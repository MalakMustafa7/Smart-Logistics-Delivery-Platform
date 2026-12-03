package com.example.smartlogistics.dto;

import java.math.BigDecimal;

public record AgentRouteDTO(
        Long agentId,
        BigDecimal durationInSeconds,
        BigDecimal distanceInMeters
) {
}
