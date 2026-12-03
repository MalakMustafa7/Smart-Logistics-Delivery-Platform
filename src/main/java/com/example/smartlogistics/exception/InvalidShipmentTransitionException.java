package com.example.smartlogistics.exception;

public class InvalidShipmentTransitionException extends RuntimeException{
    public InvalidShipmentTransitionException(String message) {
        super(message);
    }
}
