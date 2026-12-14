package com.example.yugioh.importation;


import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "yugioh.jwt")
public record JwtProperties(
        String issuer,
        long accessTokenExpiration,
        long refreshTokenExpiration
) {}