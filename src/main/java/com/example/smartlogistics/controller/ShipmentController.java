package com.example.smartlogistics.controller;

import com.example.smartlogistics.dto.AgentRouteDTO;
import com.example.smartlogistics.dto.NearestAgentDTO;
import com.example.smartlogistics.dto.ShipmentRequest;
import com.example.smartlogistics.dto.ShipmentResponse;
import com.example.smartlogistics.service.ShipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/shipments")
@RestController
@RequiredArgsConstructor
public class ShipmentController {
    private final ShipmentService shipmentService;


    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ShipmentResponse> createShipment(
            @Valid @RequestBody ShipmentRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long customerId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shipmentService.createShipment(request, customerId));
    }


}
