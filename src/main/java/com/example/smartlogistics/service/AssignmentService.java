package com.example.smartlogistics.service;

import com.example.smartlogistics.config.AssignmentProperties;
import com.example.smartlogistics.domain.Shipment;
import com.example.smartlogistics.domain.ShipmentStatusHistory;
import com.example.smartlogistics.dto.NearestAgentDTO;
import com.example.smartlogistics.dto.ShipmentStatusTransitionResult;
import com.example.smartlogistics.enums.ActorType;
import com.example.smartlogistics.enums.AgentStatus;
import com.example.smartlogistics.enums.ShipmentStatus;
import com.example.smartlogistics.exception.InvalidOperationException;
import com.example.smartlogistics.exception.ResourceNotFoundException;
import com.example.smartlogistics.repository.DeliveryAgentRepository;
import com.example.smartlogistics.repository.ShipmentRepository;
import com.example.smartlogistics.repository.ShipmentStatusHistoryRepository;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final ShipmentRepository shipmentRepository;
    private final AssignmentProperties assignmentProperties;
    private final ShipmentStatusHistoryRepository shipmentStatusHistoryRepository;

    @Transactional
    public  void assignAgent(Long shipmentId){
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(()->
                        new ResourceNotFoundException(ErrorMessages.SHIPMENT_NOT_FOUND));
        List<NearestAgentDTO> agents = findNearestAgentsForShipment(shipment);
        for (NearestAgentDTO agent : agents){
            int updated = deliveryAgentRepository.compareAndSetStatus(agent.id(),
                                                     AgentStatus.AVAILABLE,AgentStatus.BUSY);
            if(updated == 1){
                shipment.setDeliveryAgent(
                        deliveryAgentRepository.getReferenceById(agent.id())
                );
                shipment.setStatus(ShipmentStatus.ASSIGNED);
                recordStatusHistory(shipment);

                break;
            }
        }
    }

    private List<NearestAgentDTO> findNearestAgentsForShipment(Shipment shipment) {


        if(shipment.getStatus() != ShipmentStatus.PENDING){
           throw new InvalidOperationException(ErrorMessages.SHIPMENT_NOT_PENDING);
        }

        Instant freshAfter = Instant.now()
                .minus(assignmentProperties.locationFreshness());

        return deliveryAgentRepository.findNearestAvailableAgents(shipment.getPickupAddress().getLongitude(),
                                                                  shipment.getPickupAddress().getLatitude(),
                                                                  freshAfter,
                                                                  assignmentProperties.maxDistanceMeters(),
                                                                  assignmentProperties.candidateLimit());

    }
    private void recordStatusHistory(Shipment shipment) {
        ShipmentStatusHistory history = new ShipmentStatusHistory();

        history.setShipment(shipment);
        history.setPreviousStatus(ShipmentStatus.PENDING);
        history.setNewStatus(ShipmentStatus.ASSIGNED);
        history.setActorType(ActorType.SYSTEM);

        shipmentStatusHistoryRepository.save(history);


    }
}
