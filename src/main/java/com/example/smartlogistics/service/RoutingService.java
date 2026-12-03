package com.example.smartlogistics.service;

import com.example.smartlogistics.client.ORSClient;
import com.example.smartlogistics.dto.*;
import com.example.smartlogistics.exception.InvalidORSResponseException;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoutingService {
    private final ORSClient orsClient;

    @Value("${app.ors.api-key}")
    private  String apiKey;

    public ORSSummary getRoute(Coordinate from, Coordinate to) {
        ORSRequest request = new ORSRequest(
                List.of(toOrsPoint(from), toOrsPoint(to)),
                false,
                false
        );
        ORSResponse response = orsClient.calculateDistance(apiKey,request);
        return extractSummary(response);
    }

    private List<Double> toOrsPoint(Coordinate coordinate) {
        return List.of(coordinate.longitude(), coordinate.latitude());
    }

    private ORSSummary extractSummary(ORSResponse response) {
        if (response == null) {
            throw new InvalidORSResponseException(ErrorMessages.ORS_NULL_RESPONSE);
        }

        List<ORSRoute> routes = response.routes();
        if (routes == null || routes.isEmpty()) {
            throw new InvalidORSResponseException(ErrorMessages.ORS_NO_ROUTES);
        }

        ORSRoute route = routes.getFirst();
        if (route == null || route.summary() == null) {
            throw new InvalidORSResponseException(ErrorMessages.ORS_INVALID_ROUTE_SUMMARY);
        }

        ORSSummary summary = route.summary();
        if (summary.distance() == null || summary.duration() == null) {
            throw new InvalidORSResponseException(ErrorMessages.ORS_INCOMPLETE_SUMMARY);
        }

        return summary;
    }
}
