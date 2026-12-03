package com.example.smartlogistics.listener;

import com.example.smartlogistics.dto.ShipmentCreatedEvent;
import com.example.smartlogistics.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class ShipmentCreatedEventListener {

    private final AssignmentService assignmentService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Async("assignmentTaskExecutor")
    public void handleShipmentCreated(ShipmentCreatedEvent event) {

        try {
            log.info(
                    "Received ShipmentCreatedEvent for shipmentId: {}",
                    event.shipmentId());

            assignmentService.assignAgent(event.shipmentId());

        } catch (RuntimeException ex) {
            log.error(
                    "Failed to assign agent for shipment {}. The scheduler will retry.",
                    event.shipmentId(),
                    ex
            );
        }
    }
}
