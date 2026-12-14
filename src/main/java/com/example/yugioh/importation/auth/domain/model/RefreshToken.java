package com.example.yugioh.importation.auth.domain.model;

import java.time.Instant;
import java.util.Objects;

public record RefreshToken(
        Long id,
        Long userId,
        String tokenHash,
        Instant expiresAt,
        Instant revokedAt
) {

    public RefreshToken {
        Objects.requireNonNull(userId);
        Objects.requireNonNull(tokenHash);
        Objects.requireNonNull(expiresAt);
    }

    public boolean isExpired() {
        return !expiresAt.isAfter(Instant.now());
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isValid() {
        return !isExpired() && !isRevoked();
    }

    public RefreshToken revoke() {
        if (isRevoked()) {
            return this;
        }

        return new RefreshToken(
                id,
                userId,
                tokenHash,
                expiresAt,
                Instant.now()
        );
    }

    public static RefreshToken create(
            Long userId,
            String tokenHash,
            Instant expiresAt
    ) {
        return new RefreshToken(
                null,
                userId,
                tokenHash,
                expiresAt,
                null
        );
    }
}