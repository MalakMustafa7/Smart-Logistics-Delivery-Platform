package com.example.smartlogistics.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record QuoteRequest(
        @NotNull(message = "{quote.pickup.required}")
        @Valid
        AddressRequest pickupAddress,

        @NotNull(message = "{quote.dropoff.required}")
        @Valid
        AddressRequest dropoffAddress,

        @NotBlank(message = "{quote.description.required}")
        @Size(max = 500, message = "{quote.description.size}")
        String description,

        @NotNull(message = "{quote.weight.required}")
        @DecimalMin(value = "0.001", message = "{quote.weight.min}")
        @Digits(integer = 5, fraction = 3,
                message = "{quote.weight.digits}")
        BigDecimal weight

) {
}
