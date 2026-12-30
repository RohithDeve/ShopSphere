
package com.shopsphere.product.service;

import com.shopsphere.product.entity.RefreshToken;
import com.shopsphere.product.repository.RefreshTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
public class RefreshTokenRotationWorker {

    private final RefreshTokenRepository repository;
    private final long refreshExpiration;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenRotationWorker(
            RefreshTokenRepository repository,
            @Value("${app.jwt.refresh-expiration}") long refreshExpiration) {

        this.repository = repository;
        this.refreshExpiration = refreshExpiration;
    }

    public enum Status {
        SUCCESS,
        INVALID,
        EXPIRED,
        REUSE_DETECTED
    }

    public record RotationResult(
            Status status,
            String newRawToken,
            Long userId
    ) {}

    // Generate a cryptographically secure random token
    private String generateRawToken() {

        byte[] randomBytes = new byte[64];

        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Generate SHA-256 hash of the refresh token
    private String hashTokenValue(String token) {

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

    @Transactional
    public RotationResult rotate(String rawToken) {

        String oldHash = hashTokenValue(rawToken);

        var optionalToken =
                repository.findByTokenHashForUpdate(oldHash);

        if (optionalToken.isEmpty()) {

            return new RotationResult(
                    Status.INVALID, null, null
            );
        }

        RefreshToken existingToken = optionalToken.get();

        // Detect reuse of an already revoked token
        if (existingToken.isRevoked()) {

            revokeFamily(existingToken.getFamilyId());

            return new RotationResult(
                    Status.REUSE_DETECTED, null, null
            );
        }

        Instant now = Instant.now();

        // Check expiration
        if (!existingToken.getExpiresAt().isAfter(now)) {

            existingToken.setRevokedAt(now);

            return new RotationResult(
                    Status.EXPIRED, null, null
            );
        }

        // Generate replacement refresh token
        String newRawToken = generateRawToken();

        String newHash = hashTokenValue(newRawToken);

        // Revoke previous token
        existingToken.setRevokedAt(now);

        existingToken.setReplacedByTokenHash(newHash);

        // Create replacement token
        RefreshToken newToken = new RefreshToken();

        newToken.setUserId(existingToken.getUserId());

        newToken.setFamilyId(existingToken.getFamilyId());

        newToken.setTokenHash(newHash);

        newToken.setCreatedAt(now);

        newToken.setExpiresAt(
                now.plusMillis(refreshExpiration)
        );

        repository.save(newToken);

        // Return new token and associated user ID
        return new RotationResult(
                Status.SUCCESS,
                newRawToken,
                existingToken.getUserId()
        );
    }

    // Revoke every token belonging to this session
    private void revokeFamily(UUID familyId) {

        var tokens = repository.findAllByFamilyId(familyId);

        Instant now = Instant.now();

        for (RefreshToken token : tokens) {

            if (!token.isRevoked()) {

                token.setRevokedAt(now);
            }
        }
    }
}
