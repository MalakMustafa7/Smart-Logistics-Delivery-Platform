package com.example.smartlogistics.security.refreshtoken;

import java.util.UUID;

public record CreatedRefreshToken(
        String rawToken,
        UUID familyId
) {
}
