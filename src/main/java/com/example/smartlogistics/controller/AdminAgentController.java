package com.example.smartlogistics.controller;


import com.example.smartlogistics.dto.AgentApprovalResponse;
import com.example.smartlogistics.service.AdminAgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/delivery-agents")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminAgentController {

    private final AdminAgentService adminAgentService;

    @PatchMapping("/{agentId}/approve")
    public ResponseEntity<AgentApprovalResponse> approveAgent(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(
                adminAgentService.approveAgent(agentId)
        );
    }

    @PatchMapping("/{agentId}/reject")
    public ResponseEntity<AgentApprovalResponse> rejectAgent(
            @PathVariable Long agentId) {

        return ResponseEntity.ok(
                adminAgentService.rejectAgent(agentId)
        );
    }
}
