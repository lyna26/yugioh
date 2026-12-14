package com.example.yugioh.infrastructure.out.persistence.auth;

import com.example.yugioh.infrastructure.out.persistence.auth.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface  RefreshTokenJpaRepository
        extends JpaRepository<RefreshTokenEntity, Long> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);

    void deleteAllByUserId(Long userId);

    @Modifying
    @Query("""
    UPDATE RefreshTokenEntity token
    SET token.revokedAt = :now
    WHERE token.tokenHash = :tokenHash
      AND token.revokedAt IS NULL
      AND token.expiresAt > :now
""")
    int revokeIfActive(
            @Param("tokenHash") String tokenHash,
            @Param("now") Instant now
    );
}