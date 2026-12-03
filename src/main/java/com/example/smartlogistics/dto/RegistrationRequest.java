package com.example.smartlogistics.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank(message = "{validation.name.notblank}")
        @Size(max = 100, message = "{validation.name.size}")
        String name,

        @NotBlank(message = "{validation.email.notblank}")
        @Email(message = "{validation.email.invalid}")
        @Size(max = 255, message = "{validation.email.size}")
        String email,

        @NotBlank(message = "{validation.password.notblank}")
        @Size(min = 8, max = 72, message = "{validation.password.size}")
        String password
) {
}
