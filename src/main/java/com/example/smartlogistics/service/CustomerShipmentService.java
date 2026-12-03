package com.example.smartlogistics.service;

import com.example.smartlogistics.domain.Shipment;
import com.example.smartlogistics.domain.ShipmentStatusHistory;
import com.example.smartlogistics.dto.PageResponseDTO;
import com.example.smartlogistics.dto.ShipmentResponse;
import com.example.smartlogistics.dto.ShipmentStatusHistoryResponse;
import com.example.smartlogistics.exception.ResourceNotFoundException;
import com.example.smartlogistics.mapper.PageMapper;
import com.example.smartlogistics.mapper.ShipmentMapper;
import com.example.smartlogistics.repository.ShipmentRepository;
import com.example.smartlogistics.repository.ShipmentStatusHistoryRepository;
import com.example.smartlogistics.utility.ErrorMessages;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ShipmentStatusHistoryRepository shipmentStatusHistoryRepository;
    private final ShipmentMapper shipmentMapper;

    public PageResponseDTO<ShipmentResponse> getCustomerShipments(
            Long customerId,
            Pageable pageable
    ) {

        Page<ShipmentResponse> shipments = shipmentRepository
                .findAllByCustomer_Id(customerId, pageable)
                .map(shipmentMapper::toResponse);

        return PageMapper.toPageResponseDTO(shipments);
    }


    public ShipmentResponse getShipmentDetails(Long shipmentId, Long customerId) {
        Shipment shipment = getCustomerShipment(shipmentId, customerId);
        return shipmentMapper.toResponse(shipment);
    }


    public List<ShipmentStatusHistoryResponse> getShipmentStatusHistory(
            Long shipmentId,
            Long customerId
    ) {
        getCustomerShipment(shipmentId, customerId);

        return shipmentStatusHistoryRepository
                .findAllByShipment_IdOrderByCreatedAtAscIdAsc(shipmentId)
                .stream()
                .map(this::toStatusHistoryResponse)
                .toList();
    }


    private Shipment getCustomerShipment(Long shipmentId, Long customerId) {
        return shipmentRepository
                .findByIdAndCustomer_Id(shipmentId, customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                ErrorMessages.SHIPMENT_NOT_FOUND
                        )
                );
    }


    private ShipmentStatusHistoryResponse toStatusHistoryResponse(ShipmentStatusHistory history) {
        return new ShipmentStatusHistoryResponse(
                history.getPreviousStatus(),
                history.getNewStatus(),
                history.getActorType(),
                history.getCreatedAt()
        );
    }
}