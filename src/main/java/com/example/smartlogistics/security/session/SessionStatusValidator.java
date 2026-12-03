package com.example.smartlogistics.security.session;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SessionStatusValidator implements OAuth2TokenValidator<Jwt> {

    private final UserSessionRepository userSessionRepository;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String sid = token.getClaimAsString("sid");
        Long tokenVersion = token.getClaim("ver");
        if (sid == null || sid.isBlank() || tokenVersion == null) {
            return invalidToken();
        }
        UUID sessionId;
        try {
            sessionId = UUID.fromString(sid);
        } catch (IllegalArgumentException ex) {
            return invalidToken();
        }
        Optional<UserSession> result =
                userSessionRepository.findByIdAndRevokedFalse(sessionId);

        if (result.isEmpty()) {
            return invalidToken();
        }

        UserSession session = result.get();
        Instant now = Instant.now();

        if (!session.getExpiredAt().isAfter(now) ||
                !Objects.equals(session.getCurrentAccessTokenVersion(), tokenVersion)) {
            return invalidToken();
        }

        return OAuth2TokenValidatorResult.success();
    }
    private OAuth2TokenValidatorResult invalidToken() {
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                        "invalid_token",
                        "Session is not active",
                        null
                )
        );
    }
}
