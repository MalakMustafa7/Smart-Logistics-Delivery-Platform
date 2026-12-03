package com.example.smartlogistics.service;

import com.example.smartlogistics.domain.DeliveryAgent;
import com.example.smartlogistics.domain.Shipment;
import com.example.smartlogistics.domain.ShipmentStatusHistory;
import com.example.smartlogistics.dto.ShipmentStatusTransitionResult;
import com.example.smartlogistics.enums.ActorType;
import com.example.smartlogistics.enums.AgentApprovalStatus;
import com.example.smartlogistics.enums.AgentStatus;
import com.example.smartlogistics.enums.ShipmentStatus;
import com.example.smartlogistics.exception.AccessDeniedException;
import com.example.smartlogistics.exception.InvalidOperationException;
import com.example.smartlogistics.exception.InvalidShipmentTransitionException;
import com.example.smartlogistics.exception.ResourceNotFoundException;
import com.example.smartlogistics.repository.DeliveryAgentRepository;
import com.example.smartlogistics.repository.ShipmentRepository;
import com.example.smartlogistics.repository.ShipmentStatusHistoryRepository;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShipmentStatusTransitionService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusHistoryRepository shipmentStatusHistoryRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;

    @Transactional
    public ShipmentStatusTransitionResult confirmPickup(Long shipmentId, Long userId) {
        return transitionStatus(
                shipmentId,
                ShipmentStatus.PICKED_UP,
                userId
        );
    }

    @Transactional
    public ShipmentStatusTransitionResult startDelivery(Long shipmentId, Long userId) {
        return transitionStatus(
                shipmentId,
                ShipmentStatus.IN_TRANSIT,
                userId
        );
    }

    @Transactional
    public ShipmentStatusTransitionResult confirmDelivery(Long shipmentId, Long userId) {
        return transitionStatus(
                shipmentId,
                ShipmentStatus.DELIVERED,
                userId
        );
    }

    @Transactional
    public ShipmentStatusTransitionResult reportDeliveryFailure(Long shipmentId, Long userId) {
        return transitionStatus(
                shipmentId,
                ShipmentStatus.DELIVERY_FAILED,
                userId
        );
    }

    private ShipmentStatusTransitionResult transitionStatus(Long shipmentId, ShipmentStatus newStatus, Long userId
    ) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorMessages.SHIPMENT_NOT_FOUND)
                );

        DeliveryAgent deliveryAgent = deliveryAgentRepository.findByUserIdAndApprovalStatus(userId,
                                                               AgentApprovalStatus.APPROVED )
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorMessages.DELIVERY_AGENT_NOT_FOUND)
                );

        if (shipment.getDeliveryAgent() == null) {
            throw new InvalidOperationException(
                    ErrorMessages.SHIPMENT_NOT_ASSIGNED
            );
        }

        validateAgentOwnership(deliveryAgent.getId(), shipment.getDeliveryAgent().getId());

        ShipmentStatus previousStatus = shipment.getStatus();

        if (!previousStatus.canTransitionTo(newStatus)) {
            throw new InvalidShipmentTransitionException(
                    String.format(
                            ErrorMessages.INVALID_SHIPMENT_STATUS_TRANSITION,
                            previousStatus,
                            newStatus
                    )
            );
        }

        shipment.setStatus(newStatus);
        if (newStatus == ShipmentStatus.DELIVERED || newStatus == ShipmentStatus.DELIVERY_FAILED) {
            int released = deliveryAgentRepository.compareAndSetStatus(
                    deliveryAgent.getId(), AgentStatus.BUSY, AgentStatus.AVAILABLE);
            if (released == 0) {
                log.warn("Agent {} was not BUSY when finishing shipment {}", deliveryAgent.getId(), shipmentId);
            }
        }

        return recordStatusHistory(
                shipment,
                previousStatus,
                newStatus,
                deliveryAgent.getId()
        );
    }

    private void validateAgentOwnership(Long actorAgentId, Long assignedAgentId) {
        if (!Objects.equals(actorAgentId, assignedAgentId)) {
            throw new AccessDeniedException(
                    ErrorMessages.SHIPMENT_NOT_ASSIGNED_TO_AGENT
            );
        }
    }


    private ShipmentStatusTransitionResult recordStatusHistory(
            Shipment shipment,
            ShipmentStatus previousStatus,
            ShipmentStatus newStatus,
            Long actorId
    ) {
        ShipmentStatusHistory history = new ShipmentStatusHistory();

        history.setShipment(shipment);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setActorId(actorId);
        history.setActorType(ActorType.DELIVERY_AGENT);

        shipmentStatusHistoryRepository.save(history);

        return new ShipmentStatusTransitionResult(
                shipment.getId(),
                previousStatus,
                newStatus
        );
    }
}
