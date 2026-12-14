package com.example.yugioh.importation.infrastructure.out.security;

import com.example.yugioh.importation.JwtProperties;
import com.example.yugioh.importation.auth.application.RefreshTokenEntity;
import com.example.yugioh.importation.auth.application.RefreshTokenRepositoryPort;
import com.example.yugioh.importation.auth.domain.model.RefreshToken;
import com.example.yugioh.importation.auth.infra.OUT.security.RefreshTokenJpaMapper;
import com.example.yugioh.importation.auth.infra.OUT.security.RefreshTokenJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenJpaAdapter
        implements RefreshTokenRepositoryPort {


    private final RefreshTokenJpaRepository jpaRepository;
    private final RefreshTokenJpaMapper mapper;

    private final SecureRandom secureRandom = new SecureRandom();
    private final JwtProperties jwtProperties;


    @Override
    @Transactional
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenEntity entity = mapper.toEntity(refreshToken);

        RefreshTokenEntity saved = jpaRepository.save(entity);

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jpaRepository.findByTokenHash(tokenHash)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public void deleteByTokenHash(String tokenHash) {
        jpaRepository.deleteByTokenHash(tokenHash);
    }

    @Override
    @Transactional
    public void deleteAllByUserId(Long userId) {
        jpaRepository.deleteAllByUserId(userId);
    }

    @Override
    public String generate() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    @Override
    public String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }

    @Override
    public Duration refreshTokenLifetime() {
        return Duration.ofMillis(
                jwtProperties.refreshTokenExpiration()
        );
    }

    @Transactional
    @Override
    public boolean revokeIfActive(String tokenHash, Instant now) {
        return jpaRepository.revokeIfActive(tokenHash, now) == 1;
    }
}