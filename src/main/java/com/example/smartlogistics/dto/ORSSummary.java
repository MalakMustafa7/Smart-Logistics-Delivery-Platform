package com.example.smartlogistics.dto;

import java.math.BigDecimal;

public record ORSSummary(
        BigDecimal distance,
        BigDecimal duration
) {
}
