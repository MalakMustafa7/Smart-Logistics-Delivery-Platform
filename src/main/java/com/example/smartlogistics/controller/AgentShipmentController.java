package com.example.smartlogistics.controller;


import com.example.smartlogistics.dto.PageResponseDTO;
import com.example.smartlogistics.dto.ShipmentResponse;
import com.example.smartlogistics.service.AgentShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agent/shipments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class AgentShipmentController {

    private final AgentShipmentService agentShipmentService;

    @GetMapping
    public ResponseEntity<PageResponseDTO<ShipmentResponse>> getAssignedShipments(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                agentShipmentService.getAssignedShipments(userId, pageable)
        );
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ShipmentResponse> getShipmentDetails(
            @PathVariable Long shipmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long userId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                agentShipmentService.getShipmentDetails(shipmentId, userId)
        );
    }
}
