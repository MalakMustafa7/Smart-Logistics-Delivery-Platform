package com.example.smartlogistics.exception;

public class RefreshTokenReuseException extends RuntimeException{
    public RefreshTokenReuseException() {
        super("Refresh token reuse detected");
    }
}
