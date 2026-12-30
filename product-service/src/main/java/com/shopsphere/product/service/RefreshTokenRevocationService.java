
package com.shopsphere.product.service;

import com.shopsphere.product.entity.RefreshToken;
import com.shopsphere.product.repository.RefreshTokenRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenRevocationService {

    private final RefreshTokenRepository repository;

    public RefreshTokenRevocationService(
            RefreshTokenRepository repository) {
        this.repository = repository;
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public void revokeFamily(UUID familyId) {

        var tokens = repository.findAllByFamilyId(familyId);

        Instant now = Instant.now();

        for (RefreshToken token : tokens) {

            if (!token.isRevoked()) {
                token.setRevokedAt(now);
            }
        }

        repository.saveAll(tokens);
    }
}
