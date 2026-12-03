package com.example.smartlogistics.service;

import com.example.smartlogistics.dto.QuoteTokenData;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class QuoteTokenService {
    private final SecretKey secretKey;
    private final long expirationMs;

    public QuoteTokenService(
            @Value("${app.quote-token.secret}") String secret,
            @Value("${app.quote-token.expiration-ms}") long expirationMs
    ) {
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
    }

    public String generateToken(QuoteTokenData data) {

        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationMs);

        String quoteId = UUID.randomUUID().toString();
        return Jwts.builder()
                .id(quoteId)
                .subject(data.customerId().toString())
                .claim("tokenType", "SHIPMENT_QUOTE")
                .claim("pickupAddress", data.pickupAddress())
                .claim("dropoffAddress", data.dropoffAddress())
                .claim("description", data.description())
                .claim("weight", data.weight())
                .claim("distanceInMeters", data.distanceInMeters())
                .claim("durationInSeconds", data.durationInSeconds())
                .claim("price", data.price())
                .claim("ratePerKm", data.ratePerKm())
                .claim("currency", data.currency())
                .claim("pricingVersion", data.pricingVersion())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();
    }

}
