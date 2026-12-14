package com.example.yugioh.importation.auth.application;

import com.example.yugioh.importation.auth.domain.model.RefreshToken;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepositoryPort {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);

    void deleteAllByUserId(Long userId);

    String generate();

    String hash(String rawToken);

    Duration refreshTokenLifetime();

    boolean revokeIfActive(String tokenHash, Instant now);
}