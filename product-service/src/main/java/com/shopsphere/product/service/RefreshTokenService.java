
package com.shopsphere.product.service;

import com.shopsphere.product.entity.RefreshToken;
import com.shopsphere.product.repository.RefreshTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final long refreshExpiration;

    private final SecureRandom secureRandom = new SecureRandom();
    private final RefreshTokenRevocationService revocationService;
    private final RefreshTokenRotationWorker rotationWorker;

    public RefreshTokenService(
            RefreshTokenRepository repository,
            RefreshTokenRevocationService revocationService,
            @Value("${app.jwt.refresh-expiration}")
            long refreshExpiration,RefreshTokenRotationWorker rotationWorker ) {

        this.repository = repository;
        this.revocationService = revocationService;
        this.refreshExpiration = refreshExpiration;
        this.rotationWorker = rotationWorker;
    }

    // Generate a cryptographically secure random token
    public String generateRawToken() {

        byte[] randomBytes = new byte[64];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Convert raw token into SHA-256 hash
    public String hashTokenValue(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable",
                    exception
            );
        }
    }

    // Create the initial refresh token after login
    @Transactional
    public String createRefreshToken(Long userId) {

        String rawToken = generateRawToken();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUserId(userId);
        refreshToken.setTokenHash(hashTokenValue(rawToken));
        refreshToken.setFamilyId(UUID.randomUUID());
        refreshToken.setCreatedAt(Instant.now());
        refreshToken.setExpiresAt(
                Instant.now().plusMillis(refreshExpiration)
        );

        repository.save(refreshToken);

        return rawToken;
    }

    // Rotate an existing refresh token

    public RotatedToken rotateRefreshToken(String rawToken) {

        RefreshTokenRotationWorker.RotationResult result =
                rotationWorker.rotate(rawToken);

        return switch (result.status()) {

            case SUCCESS -> new RotatedToken(
                    result.newRawToken(),
                    result.userId()
            );

            case INVALID -> throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid refresh token"
            );

            case EXPIRED -> throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token expired"
            );

            case REUSE_DETECTED -> throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token reuse detected. Please login again."
            );
        };
    }

    public long getRefreshExpiration() {
        return refreshExpiration;
    }

    public record RotatedToken(
            String refreshToken,
            Long userId
    ) {}
}
