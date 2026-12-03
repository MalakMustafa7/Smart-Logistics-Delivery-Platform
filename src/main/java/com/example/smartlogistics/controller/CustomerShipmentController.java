package com.example.smartlogistics.controller;

import com.example.smartlogistics.dto.PageResponseDTO;
import com.example.smartlogistics.dto.ShipmentResponse;
import com.example.smartlogistics.dto.ShipmentStatusHistoryResponse;
import com.example.smartlogistics.service.CustomerShipmentService;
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

import java.util.List;

@RestController
@RequestMapping("customer/shipments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerShipmentController {

    private final CustomerShipmentService customerShipmentService;


    @GetMapping
    public ResponseEntity<PageResponseDTO<ShipmentResponse>> getCustomerShipments(
            @AuthenticationPrincipal Jwt jwt,

            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable
    ) {

        Long customerId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                customerShipmentService.getCustomerShipments(
                        customerId,
                        pageable
                )
        );
    }


    @GetMapping("/{shipmentId}")
    public ResponseEntity<ShipmentResponse> getShipmentDetails(
            @PathVariable Long shipmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long customerId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                customerShipmentService.getShipmentDetails(shipmentId, customerId)
        );
    }


    @GetMapping("/{shipmentId}/status-history")
    public ResponseEntity<List<ShipmentStatusHistoryResponse>> getShipmentStatusHistory(
            @PathVariable Long shipmentId,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long customerId = Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                customerShipmentService.getShipmentStatusHistory(shipmentId, customerId)
        );
    }
}