package com.example.smartlogistics.dto;

import java.util.List;

public record ORSRequest(
        List<List<Double>> coordinates,
        boolean instructions,
        boolean geometry
) {
}
