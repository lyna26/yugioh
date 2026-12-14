package com.example.yugioh.infrastructure.out.security;


import com.example.yugioh.infrastructure.config.JwtProperties;
import com.example.yugioh.application.port.out.auth.AccessTokenGeneratorPort;
import com.example.yugioh.domain.user.model.User;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAccessTokenAdapter
        implements AccessTokenGeneratorPort {

    private final JwtProperties properties;
    private final SecretKey secretKey;

    @Override
    public String generate(User user) {

        Instant now = Instant.now();

        Instant expiration = now.plusMillis(
                properties.accessTokenExpiration()
        );

        return Jwts.builder()
                .subject(user.id().toString())
                .issuer(properties.issuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .id(UUID.randomUUID().toString())
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }
}