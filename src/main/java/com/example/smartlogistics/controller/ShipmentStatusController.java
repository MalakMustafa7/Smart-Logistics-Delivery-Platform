package com.example.smartlogistics.controller;


import com.example.smartlogistics.dto.ShipmentStatusTransitionResult;
import com.example.smartlogistics.service.ShipmentStatusTransitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/status/shipments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class ShipmentStatusController {

    private final ShipmentStatusTransitionService shipmentStatusTransitionService;

    @PatchMapping("/{shipmentId}/pickup")
    public ResponseEntity<ShipmentStatusTransitionResult> confirmPickup(
            @PathVariable Long shipmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        ShipmentStatusTransitionResult result =
                shipmentStatusTransitionService.confirmPickup(shipmentId, userId);

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{shipmentId}/start-delivery")
    public ResponseEntity<ShipmentStatusTransitionResult> startDelivery(
            @PathVariable Long shipmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        ShipmentStatusTransitionResult result =
                shipmentStatusTransitionService.startDelivery(shipmentId, userId);

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{shipmentId}/confirm-delivery")
    public ResponseEntity<ShipmentStatusTransitionResult> confirmDelivery(
            @PathVariable Long shipmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        ShipmentStatusTransitionResult result =
                shipmentStatusTransitionService.confirmDelivery(shipmentId, userId);

        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{shipmentId}/report-failure")
    public ResponseEntity<ShipmentStatusTransitionResult> reportDeliveryFailure(
            @PathVariable Long shipmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        ShipmentStatusTransitionResult result =
                shipmentStatusTransitionService.reportDeliveryFailure(shipmentId, userId);

        return ResponseEntity.ok(result);
    }
}
