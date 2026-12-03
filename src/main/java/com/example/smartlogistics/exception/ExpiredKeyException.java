package com.example.smartlogistics.exception;

public class ExpiredKeyException extends RuntimeException{
    public ExpiredKeyException(String message) {
        super(message);
    }
}
