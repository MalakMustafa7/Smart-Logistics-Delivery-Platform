package com.example.smartlogistics.service;

import com.example.smartlogistics.config.PricingProperties;
import com.example.smartlogistics.domain.DeliveryAgent;
import com.example.smartlogistics.domain.Shipment;
import com.example.smartlogistics.dto.PageResponseDTO;
import com.example.smartlogistics.dto.ShipmentResponse;
import com.example.smartlogistics.enums.AgentApprovalStatus;
import com.example.smartlogistics.exception.ResourceNotFoundException;
import com.example.smartlogistics.mapper.PageMapper;
import com.example.smartlogistics.mapper.ShipmentMapper;
import com.example.smartlogistics.repository.DeliveryAgentRepository;
import com.example.smartlogistics.repository.ShipmentRepository;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgentShipmentService {
    private final ShipmentRepository shipmentRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final ShipmentMapper shipmentMapper;


    public PageResponseDTO<ShipmentResponse> getAssignedShipments(Long userId,
                                                                  Pageable pageable) {
        DeliveryAgent agent = getDeliveryAgent(userId);

        Page<ShipmentResponse> shipments = shipmentRepository
                .findAllByDeliveryAgent_Id(agent.getId(), pageable)
                .map(shipmentMapper::toResponse);

        return PageMapper.toPageResponseDTO(shipments);
    }

    public ShipmentResponse getShipmentDetails(Long shipmentId, Long userId) {
        DeliveryAgent agent = getDeliveryAgent(userId);

        Shipment shipment = shipmentRepository
                .findByIdAndDeliveryAgent_Id(shipmentId, agent.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorMessages.SHIPMENT_NOT_FOUND)
                );

        return shipmentMapper.toResponse(shipment);
    }

    private DeliveryAgent getDeliveryAgent(Long userId) {
        return deliveryAgentRepository.findByUserIdAndApprovalStatus(userId,
                        AgentApprovalStatus.APPROVED)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                ErrorMessages.DELIVERY_AGENT_NOT_FOUND
                        )
                );
    }
}
