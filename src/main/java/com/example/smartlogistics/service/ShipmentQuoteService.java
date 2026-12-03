package com.example.smartlogistics.service;

import com.example.smartlogistics.client.ORSClient;
import com.example.smartlogistics.config.PricingProperties;
import com.example.smartlogistics.dto.*;
import com.example.smartlogistics.exception.InvalidORSResponseException;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShipmentQuoteService {
    private final RoutingService routingService;
    private final PricingService pricingService;
    private final QuoteTokenService quoteTokenService;
    private final PricingProperties pricingProperties;


    public QuoteResponse generateQuote(QuoteRequest request, Long customerId) {
        AddressRequest pickup = request.pickupAddress();
        AddressRequest dropoff = request.dropoffAddress();

        ORSSummary summary = routingService.getRoute(
                new Coordinate(pickup.latitude(), pickup.longitude()),
                new Coordinate(dropoff.latitude(), dropoff.longitude()));

        BigDecimal totalPrice = pricingService.calculatePrice(summary.distance(), request.weight());
        QuoteTokenData data = new QuoteTokenData(customerId,
                pickup,
                dropoff,
                request.description(),
                request.weight(), summary.distance(),
                summary.duration(), totalPrice,
                pricingProperties.ratePerKm(),
                pricingProperties.currency(),
                pricingProperties.version());

        String token= quoteTokenService.generateToken(data);
        return new QuoteResponse(
                token,
                summary.distance(),
                summary.duration(),
                totalPrice,
                pricingProperties.currency(),
                LocalDateTime.now().plusSeconds(120)
        );

    }



}
