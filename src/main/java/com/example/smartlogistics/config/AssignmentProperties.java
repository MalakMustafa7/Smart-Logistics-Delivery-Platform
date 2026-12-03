package com.example.smartlogistics.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.assignment")
public record AssignmentProperties (
        @NotNull @Positive
        Double maxDistanceMeters,

        @NotNull
        Duration locationFreshness,

        @Min(1)
        int candidateLimit
){}


