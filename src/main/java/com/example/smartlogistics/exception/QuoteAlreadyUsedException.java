package com.example.smartlogistics.exception;

public class QuoteAlreadyUsedException extends RuntimeException{
    public QuoteAlreadyUsedException(String message) {
        super(message);
    }
}
