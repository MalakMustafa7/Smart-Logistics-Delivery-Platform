package com.example.smartlogistics.service;

import com.example.smartlogistics.dto.AddressRequest;
import com.example.smartlogistics.dto.QuoteTokenData;
import com.example.smartlogistics.dto.ValidatedQuoteData;
import com.example.smartlogistics.exception.InvalidQuoteTokenException;
import com.example.smartlogistics.utility.ErrorMessages;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;


@Component
public class QuoteTokenValidator {

    private final SecretKey secretKey;

    private static final String TOKEN_TYPE = "SHIPMENT_QUOTE";

    public QuoteTokenValidator(
            @Value("${app.quote-token.secret}") String secret
    ) {
        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );
    }

    public ValidatedQuoteData validate(String token) {

        Claims claims = parseAndVerifyToken(token);

        validateTokenType(claims);

        UUID quoteId = extractQuoteId(claims);

        Long customerId = extractCustomerId(claims);

        return extractQuoteData(claims, quoteId, customerId);
    }


    private Claims parseAndVerifyToken(String token) {

        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (ExpiredJwtException ex) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_EXPIRED
            );

        } catch (JwtException | IllegalArgumentException ex) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID
            );
        }
    }


    private void validateTokenType(Claims claims) {

        String tokenType = claims.get("tokenType", String.class);

        if (!TOKEN_TYPE.equals(tokenType)) {
            throw new InvalidQuoteTokenException(
                    ErrorMessages.INVALID_QUOTE_TOKEN_TYPE
            );
        }
    }

    private UUID extractQuoteId(Claims claims) {

        String quoteId = claims.getId();

        if (quoteId == null || quoteId.isBlank()) {
            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_MISSING_CLAIMS
            );
        }

        try {
            return UUID.fromString(quoteId);

        } catch (IllegalArgumentException ex) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID_ID
            );
        }
    }

    private Long extractCustomerId(Claims claims) {

        String customerId = claims.getSubject();

        if (customerId == null || customerId.isBlank()) {
            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_MISSING_CLAIMS
            );
        }

        try {
            return Long.parseLong(customerId);

        } catch (NumberFormatException ex) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID_CUSTOMER_ID
            );
        }
    }


    private ValidatedQuoteData extractQuoteData(
            Claims claims,
            UUID quoteId,
            Long customerId
    ) {

        AddressRequest pickupAddress = extractAddress(
                claims, "pickupAddress"
        );

        AddressRequest dropoffAddress = extractAddress(
                claims, "dropoffAddress"
        );

        String description = extractString(claims, "description");

        BigDecimal weight = extractDecimal(claims, "weight");

        BigDecimal distance = extractDecimal(claims, "distanceInMeters");

        BigDecimal duration = extractDecimal(claims, "durationInSeconds");

        BigDecimal price = extractDecimal(claims, "price");

        BigDecimal ratePerKm = extractDecimal(claims, "ratePerKm");

        String currency = extractString(claims, "currency");

        String pricingVersion = extractString(claims, "pricingVersion");

        validateQuoteData(
                description,
                weight,
                distance,
                duration,
                price,
                currency,
                pricingVersion
        );

        return new ValidatedQuoteData(
                quoteId,
                customerId,
                pickupAddress,
                dropoffAddress,
                description,
                weight,
                distance,
                duration,
                price,
                ratePerKm,
                currency,
                pricingVersion
        );
    }


    private String extractString(Claims claims, String claimName) {

        Object value = claims.get(claimName);

        if (!(value instanceof String stringValue)
                || stringValue.isBlank()) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_MISSING_CLAIMS
            );
        }

        return stringValue;
    }


    private BigDecimal extractDecimal(Claims claims, String claimName) {

        Object value = claims.get(claimName);

        if (!(value instanceof Number number)) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID_DATA
            );
        }

        try {
            return new BigDecimal(number.toString());

        } catch (NumberFormatException ex) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID_DATA
            );
        }
    }


    private AddressRequest extractAddress(
            Claims claims,
            String claimName
    ) {

        Object value = claims.get(claimName);

        if (!(value instanceof Map<?, ?> addressMap)) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID_DATA
            );
        }

        try {
            return new ObjectMapper().convertValue(
                    addressMap,
                    AddressRequest.class
            );

        } catch (IllegalArgumentException ex) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID_DATA
            );
        }
    }


    private void validateQuoteData(
            String description,
            BigDecimal weight,
            BigDecimal distance,
            BigDecimal duration,
            BigDecimal price,
            String currency,
            String pricingVersion
    ) {

        if (description == null || description.isBlank()
                || currency == null || currency.isBlank()
                || pricingVersion == null || pricingVersion.isBlank()) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_MISSING_CLAIMS
            );
        }

        if (weight.signum() <= 0
                || distance.signum() < 0
                || duration.signum() < 0
                || price.signum() < 0) {

            throw new InvalidQuoteTokenException(
                    ErrorMessages.QUOTE_TOKEN_INVALID_DATA
            );
        }
    }
}
