package com.example.smartlogistics.controller;

import com.example.smartlogistics.dto.QuoteRequest;
import com.example.smartlogistics.dto.QuoteResponse;
import com.example.smartlogistics.service.ShipmentQuoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RequestMapping("/quote")
@RestController
@RequiredArgsConstructor
public class ShipmentQuoteController {
    private final ShipmentQuoteService shipmentQuoteService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<QuoteResponse> generateQuote(
            @Valid @RequestBody QuoteRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long customerId = Long.parseLong(jwt.getSubject());
        return ResponseEntity.ok(shipmentQuoteService.generateQuote(request,customerId));
    }
}
