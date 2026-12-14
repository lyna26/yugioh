package com.example.yugioh.infrastructure.config;


import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;


@ConfigurationProperties(prefix = "security.refresh-cookie")
public record RefreshTokenCookieProperties(
        boolean secure,
        String sameSite,
        Duration maxAge
) {}
