package com.example.smartlogistics.dto;

import com.example.smartlogistics.enums.AgentApprovalStatus;

public record DeliveryAgentRegistrationResponse(
        Long userId,
        Long agentId,
        String name,
        String email,
        AgentApprovalStatus approvalStatus
) {
}
