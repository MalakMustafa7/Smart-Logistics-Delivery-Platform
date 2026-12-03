package com.example.smartlogistics.dto;

import com.example.smartlogistics.enums.AgentApprovalStatus;
import com.example.smartlogistics.enums.AgentStatus;

public record AgentApprovalResponse(
        Long agentId,
        AgentApprovalStatus approvalStatus,
        AgentStatus status
) {
}
