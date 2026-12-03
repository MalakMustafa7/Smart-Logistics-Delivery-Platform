package com.example.smartlogistics.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AddressRequest(
        @NotBlank(message = "{address.governorate.required}")
        @Size(max = 100, message = "{address.governorate.size}")
        String governorate,

        @NotBlank(message = "{address.city.required}")
        @Size(max = 100, message = "{address.city.size}")
        String city,

        @NotBlank(message = "{address.street.required}")
        @Size(max = 255, message = "{address.street.size}")
        String street,

        @NotNull(message = "{address.latitude.required}")
        @DecimalMin(value = "-90.0", message = "{address.latitude.min}")
        @DecimalMax(value = "90.0", message = "{address.latitude.max}")
        Double latitude,

        @NotNull(message = "{address.longitude.required}")
        @DecimalMin(value = "-180.0", message = "{address.longitude.min}")
        @DecimalMax(value = "180.0", message = "{address.longitude.max}")
        Double longitude

) {
}
