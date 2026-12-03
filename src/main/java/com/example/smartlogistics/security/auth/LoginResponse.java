package com.example.smartlogistics.security.auth;

public record LoginResponse(
        String email,
        String accessToken,
        String refreshToken
) {
}
