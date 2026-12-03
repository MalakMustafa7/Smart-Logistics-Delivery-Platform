package com.example.smartlogistics.dto;

import jakarta.validation.constraints.NotBlank;

public record ShipmentRequest(
        @NotBlank
        String quoteToken
) {
}
