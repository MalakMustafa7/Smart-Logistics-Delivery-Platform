package com.example.smartlogistics.exception;

public class NoAvailableAgentException extends RuntimeException{
    public NoAvailableAgentException(String message) {
        super(message);
    }
}
