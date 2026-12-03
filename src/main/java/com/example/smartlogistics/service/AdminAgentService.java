package com.example.smartlogistics.service;


import com.example.smartlogistics.domain.DeliveryAgent;
import com.example.smartlogistics.dto.AgentApprovalResponse;
import com.example.smartlogistics.enums.AgentApprovalStatus;
import com.example.smartlogistics.enums.AgentStatus;
import com.example.smartlogistics.exception.InvalidAgentApprovalStateException;
import com.example.smartlogistics.exception.UserNotFoundException;
import com.example.smartlogistics.repository.DeliveryAgentRepository;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAgentService {

    private final DeliveryAgentRepository deliveryAgentRepository;

    @Transactional
    public AgentApprovalResponse approveAgent(Long agentId) {
        return updateApprovalStatus(
                agentId,
                AgentApprovalStatus.APPROVED,
                AgentStatus.AVAILABLE
        );
    }

    @Transactional
    public AgentApprovalResponse rejectAgent(Long agentId) {
        return updateApprovalStatus(
                agentId,
                AgentApprovalStatus.REJECTED,
                AgentStatus.INACTIVE
        );
    }

    private AgentApprovalResponse updateApprovalStatus(
            Long agentId,
            AgentApprovalStatus newApprovalStatus,
            AgentStatus newAgentStatus) {

        int updatedRows = deliveryAgentRepository.transitionApprovalStatus(
                agentId,
                AgentApprovalStatus.PENDING,
                newApprovalStatus,
                newAgentStatus
        );

        if (updatedRows == 0) {
            DeliveryAgent agent = deliveryAgentRepository.findById(agentId)
                    .orElseThrow(() -> new UserNotFoundException(
                            ErrorMessages.DELIVERY_AGENT_NOT_FOUND
                    ));

            throw new InvalidAgentApprovalStateException(
                    String.format(
                            ErrorMessages.INVALID_AGENT_APPROVAL_STATE,
                            agent.getApprovalStatus()
                    )
            );
        }

        return new AgentApprovalResponse(
                agentId,
                newApprovalStatus,
                newAgentStatus
        );
    }
}
