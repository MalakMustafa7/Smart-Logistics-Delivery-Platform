package com.example.smartlogistics.scheduler;

import com.example.smartlogistics.enums.ShipmentStatus;
import com.example.smartlogistics.repository.ShipmentRepository;
import com.example.smartlogistics.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ShipmentAssignmentScheduler {

    private final ShipmentRepository shipmentRepository;
    private final AssignmentService assignmentService;

    @Value("${app.assignment.scheduler.batch-size}")
    private int batchSize;

    @Scheduled(
            fixedDelayString = "${app.assignment.scheduler.delay}"
    )
    public void retryPendingShipments() {

        List<Long> shipmentIds =
                shipmentRepository.findShipmentIdsByStatus(
                        ShipmentStatus.PENDING,
                        PageRequest.of(0, batchSize)
                );

        for (Long shipmentId : shipmentIds) {
            try {
                assignmentService.assignAgent(shipmentId);


            } catch (Exception ex) {
                log.error("Failed to assign shipment {}", shipmentId , ex);
            }
        }
    }
}