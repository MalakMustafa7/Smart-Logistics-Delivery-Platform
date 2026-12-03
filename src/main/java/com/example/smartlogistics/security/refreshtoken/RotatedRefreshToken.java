package com.example.smartlogistics.security.refreshtoken;

import com.example.smartlogistics.domain.User;

import java.util.UUID;

public record RotatedRefreshToken(
        User user,
        String rawToken,
        UUID familyId,
        long newVersion
) {
}
