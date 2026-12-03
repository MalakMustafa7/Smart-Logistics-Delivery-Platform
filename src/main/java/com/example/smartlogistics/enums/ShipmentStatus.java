package com.example.smartlogistics.enums;

import java.util.Set;

public enum ShipmentStatus {
    PENDING,
    ASSIGNED,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED,
    DELIVERY_FAILED;

    public boolean canTransitionTo(ShipmentStatus nextStatus) {
        return switch (this) {
            case PENDING -> nextStatus == ASSIGNED;
            case ASSIGNED -> nextStatus == PICKED_UP;
            case PICKED_UP -> nextStatus == IN_TRANSIT;
            case IN_TRANSIT ->
                    nextStatus == DELIVERED ||
                            nextStatus == DELIVERY_FAILED;
            case DELIVERED, DELIVERY_FAILED -> false;
        };
    }
}
