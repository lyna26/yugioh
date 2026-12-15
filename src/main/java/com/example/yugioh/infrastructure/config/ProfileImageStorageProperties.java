package com.example.yugioh.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "yugioh.storage")
public record ProfileImageStorageProperties(
        String profileImagesDir
) {
    public ProfileImageStorageProperties {
        if (profileImagesDir == null || profileImagesDir.isBlank()) {
            profileImagesDir = "uploads/profile-images";
        }
    }
}
