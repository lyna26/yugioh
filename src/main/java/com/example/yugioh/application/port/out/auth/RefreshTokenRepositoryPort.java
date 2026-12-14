package com.example.yugioh.application.port.out.auth;

import com.example.yugioh.domain.auth.model.RefreshToken;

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