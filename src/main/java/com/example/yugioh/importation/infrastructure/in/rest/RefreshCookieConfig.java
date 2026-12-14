package com.example.yugioh.importation.infrastructure.in.rest;


import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(RefreshTokenCookieProperties.class)
public class RefreshCookieConfig {
}