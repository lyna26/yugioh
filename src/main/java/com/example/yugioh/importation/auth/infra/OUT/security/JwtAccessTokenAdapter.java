package com.example.yugioh.importation.auth.infra.OUT.security;


import com.example.yugioh.importation.JwtProperties;
import com.example.yugioh.importation.auth.application.AccessTokenGeneratorPort;
import com.example.yugioh.importation.user.domain.model.User;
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