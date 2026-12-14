package com.example.yugioh.infrastructure.config;


import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "yugioh.jwt")
public record JwtProperties(
        String issuer,
        long accessTokenExpiration,
        long refreshTokenExpiration
) {}