package com.example.smartlogistics.controller;

import com.example.smartlogistics.dto.AgentLocationRequest;
import com.example.smartlogistics.service.AgentLocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class AgentLocationController {

    private final AgentLocationService agentLocationService;

    @PatchMapping("/location")
    public ResponseEntity<Void> updateLocation(
            @Valid @RequestBody AgentLocationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.valueOf(jwt.getSubject());

        agentLocationService.updateLocation(userId, request);

        return ResponseEntity.noContent().build();
    }
}