package com.example.smartlogistics.service;

import com.example.smartlogistics.config.PricingProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class PricingService {
    private final PricingProperties pricingProperties;

    public BigDecimal calculatePrice(BigDecimal distance, BigDecimal weight) {

        BigDecimal distanceCharge = calculateDistanceCharge(distance);

        BigDecimal weightCharge = calculateWeightCharge(weight);

        BigDecimal price = pricingProperties.baseFare()
                .add(distanceCharge)
                .add(weightCharge);

        return pricingProperties.minimumFare().max(price);
    }

    private BigDecimal calculateDistanceCharge(BigDecimal distanceInMeters) {

        BigDecimal distanceInKm = distanceInMeters.divide(
                BigDecimal.valueOf(1000),
                3,
                RoundingMode.HALF_UP
        );

        return distanceInKm.multiply(pricingProperties.ratePerKm());
    }

    private BigDecimal calculateWeightCharge(BigDecimal weight) {

        BigDecimal extraWeight = BigDecimal.ZERO.max(
                weight.subtract(pricingProperties.includedWeightKg())
        );

        return extraWeight.multiply(pricingProperties.ratePerExtraKg());
    }

}
