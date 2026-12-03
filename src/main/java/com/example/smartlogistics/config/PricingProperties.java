package com.example.smartlogistics.config;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "app.pricing")
public record PricingProperties(
        @NotBlank
        String version,

        @NotBlank
        String currency,

        @NotNull @DecimalMin("0.00")
        BigDecimal baseFare,

        @NotNull @DecimalMin("0.00")
        BigDecimal ratePerKm,

        @NotNull @DecimalMin("0.00")
        BigDecimal ratePerExtraKg,

        @NotNull @DecimalMin("0.00")
        BigDecimal includedWeightKg,

        @NotNull @DecimalMin("0.00")
        BigDecimal minimumFare

) {
}
