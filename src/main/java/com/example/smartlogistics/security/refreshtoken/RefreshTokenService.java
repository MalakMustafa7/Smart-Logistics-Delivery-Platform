package com.example.smartlogistics.security.refreshtoken;

import com.example.smartlogistics.domain.User;
import com.example.smartlogistics.exception.InvalidRefreshTokenException;
import com.example.smartlogistics.exception.RefreshTokenReuseException;
import com.example.smartlogistics.security.session.UserSession;
import com.example.smartlogistics.security.session.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserSessionRepository userSessionRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.jwt.refresh-expiration-ms}")
    private  long expirationMs;

    @Transactional
    public CreatedRefreshToken create(User user){
        UUID familyId = UUID.randomUUID();
        createUserSession(user,familyId);
        String refreshToken = createAndSave(user,familyId);
        return new CreatedRefreshToken(refreshToken,familyId);
    }


    @Transactional(noRollbackFor = {RefreshTokenReuseException.class,
                                    InvalidRefreshTokenException.class})
    public RotatedRefreshToken rotate(String rawToken) {
        String tokenHash = hash(rawToken);
        RefreshToken oldToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(InvalidRefreshTokenException::new);
        UUID familyId = oldToken.getFamilyId();
        UserSession session = userSessionRepository.findById(familyId)
                .orElseThrow(InvalidRefreshTokenException::new);
        if (oldToken.isRevoked()) {
            refreshTokenRepository.revokeFamily(familyId);
            session.setRevoked(true);
            throw new RefreshTokenReuseException();
        }
        Instant now = Instant.now();
        if (!oldToken.getExpiresAt().isAfter(now) ||
                !session.getExpiredAt().isAfter(now)) {
            throw new InvalidRefreshTokenException();
        }
        if (!oldToken.getUser().isEnabled()) {
            refreshTokenRepository.revokeFamily(oldToken.getFamilyId());
            session.setRevoked(true);
            throw new InvalidRefreshTokenException();
        }
        oldToken.setRevoked(true);
        long newVersion = session.getCurrentAccessTokenVersion()+1;
        session.setCurrentAccessTokenVersion(newVersion);
        String newToken = createAndSave(oldToken.getUser(), familyId);
        return new RotatedRefreshToken(oldToken.getUser(), newToken, familyId , newVersion);
    }


    @Transactional
    public void revoke(String rawToken){
        String tokenHash = hash(rawToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token->{
            UUID familyId = token.getFamilyId();
            refreshTokenRepository.revokeFamily(familyId);
            userSessionRepository.findById(familyId)
                    .ifPresent(session->session.setRevoked(true));
        });

    }

    private void createUserSession(User user,UUID familyId){
        UserSession session = new UserSession();
        Instant now = Instant.now();
        session.setId(familyId);
        session.setCurrentAccessTokenVersion(1L);
        session.setUser(user);
        session.setRevoked(false);
        session.setCreatedAt(now);
        session.setExpiredAt(now.plusMillis(expirationMs));
        userSessionRepository.save(session);
    }


    private String createAndSave(User user, UUID familyId){
        RefreshToken refreshToken = new RefreshToken();
        String rawToken = generateRawToken();
        String tokenHash = hash(rawToken);
        Instant now = Instant.now();
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setUser(user);
        refreshToken.setFamilyId(familyId);
        refreshToken.setRevoked(false);
        refreshToken.setExpiresAt(now.plusMillis(expirationMs));
        refreshToken.setCreatedAt(now);
        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    private String generateRawToken(){
        byte[]bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder()
                     .withoutPadding()
                     .encodeToString(bytes);
    }

    private String hash(String rawToken){
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);

        }catch (NoSuchAlgorithmException ex){
            throw new IllegalStateException(
                    "SHA-256 is unavailable", ex
            );

        }
    }
}
