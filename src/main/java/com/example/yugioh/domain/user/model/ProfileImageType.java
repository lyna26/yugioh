package com.example.yugioh.domain.user.model;

import java.util.Locale;

public enum ProfileImageType {
    AVATAR("avatar"),
    PLAYMATE("playmate"),
    SLEEVES("sleeves");

    private final String key;

    ProfileImageType(String key) {
        this.key = key;
    }

    public String key() {
        return key;
    }

    public static ProfileImageType fromKey(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Profile image type is required");
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);

        for (ProfileImageType type : values()) {
            if (type.key.equals(normalized)) {
                return type;
            }
        }

        throw new IllegalArgumentException("Unknown profile image type: " + value);
    }
}
