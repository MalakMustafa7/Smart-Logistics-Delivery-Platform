package com.example.smartlogistics.dto;


public record NearestAgentDTO(
        Long id,
        Double latitude,
        Double longitude,
        Double distanceInMeters
) {
}
