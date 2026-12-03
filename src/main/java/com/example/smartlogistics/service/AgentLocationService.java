package com.example.smartlogistics.service;

import com.example.smartlogistics.domain.DeliveryAgent;
import com.example.smartlogistics.dto.AgentLocationRequest;
import com.example.smartlogistics.enums.AgentApprovalStatus;
import com.example.smartlogistics.exception.ResourceNotFoundException;
import com.example.smartlogistics.repository.DeliveryAgentRepository;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AgentLocationService {

    private final DeliveryAgentRepository deliveryAgentRepository;

    @Transactional
    public void updateLocation(Long userId, AgentLocationRequest request) {

        DeliveryAgent agent = deliveryAgentRepository.findByUserIdAndApprovalStatus(userId,
                                                                       AgentApprovalStatus.APPROVED)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                ErrorMessages.DELIVERY_AGENT_NOT_FOUND
                        )
                );



        agent.setCurrentLatitude(request.latitude());
        agent.setCurrentLongitude(request.longitude());
        agent.setLastLocationUpdatedAt(Instant.now());
    }
}