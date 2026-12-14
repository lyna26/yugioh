package com.example.yugioh.infrastructure.out.security;

import com.example.yugioh.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class JwtTokenVerifierTest {

    private SecretKey secretKey;

    private JwtTokenVerifier verifier;

    @BeforeEach
    void setUp() {
        String secret = "bXlfc2VjdXJlX3Rlc3Rfa2V5XzMyX2J5dGVzX2xvbmc=";

        secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        JwtProperties properties = new JwtProperties(
                "yugioh-deck-builder",
                900_000, 900_000
        );

        verifier = new JwtTokenVerifier(secretKey, properties);
    }

    @Test
    void shouldExtractUserIdFromValidToken() {

        // Given
        String token = Jwts.builder()
                .subject("42")
                .issuer("yugioh-deck-builder")
                .issuedAt(new Date())
                .expiration(Date.from(
                        Instant.now().plusSeconds(60)
                ))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();

        // When
        Optional<Long> userId = verifier.extractUserId(token);

        // Then
        assertThat(userId).contains(42L);
    }

    @Test
    void shouldRejectExpiredToken() {

        // Given
        String token = Jwts.builder()
                .subject("42")
                .issuer("yugioh-deck-builder")
                .issuedAt(Date.from(
                        Instant.now().minusSeconds(120)
                ))
                .expiration(Date.from(
                        Instant.now().minusSeconds(60)
                ))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();

        // When
        Optional<Long> userId = verifier.extractUserId(token);

        // Then
        assertThat(userId).isEmpty();
    }
}