package com.example.yugioh.infrastructure.out.security;

import com.example.yugioh.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtTokenVerifier {
    private final SecretKey secretKey;
    private final JwtProperties properties;

    public Optional<Long> extractUserId(String token) {

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer(properties.issuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return Optional.of(
                    Long.parseLong(claims.getSubject())
            );

        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
