package com.example.smartlogistics.exception;

public class InvalidORSResponseException extends RuntimeException{
    public InvalidORSResponseException(String message) {
        super(message);
    }
}
