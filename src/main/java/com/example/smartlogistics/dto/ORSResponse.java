package com.example.smartlogistics.dto;

import java.util.List;

public record ORSResponse(
        List<ORSRoute> routes
) {
}
