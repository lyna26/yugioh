package com.example.yugioh.domain.user.model;

import com.example.yugioh.domain.auth.model.AuthProvider;
import lombok.Builder;

import java.util.Objects;

import static com.example.yugioh.domain.auth.model.AuthProvider.LOCAL;


@Builder
public record User(
        Long id,
        String username,
        String email,
        String password,
        UserRole role,
        AuthProvider provider,
        String avatarUrl,
        String playmateUrl,
        String sleevesUrl
        ) {
    public User {
        Objects.requireNonNull(username, "Username cannot be null");
        Objects.requireNonNull(email, "Email cannot be null");
        Objects.requireNonNull(provider, "Provider cannot be null");
        Objects.requireNonNull(role, "Role cannot be null");

        if (username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank");
        }

        if (email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be blank");
        }

        if (provider == LOCAL
                && (password == null || password.isBlank())) {
            throw new IllegalArgumentException(
                    "Password is required for LOCAL authentication"
            );
        }

    }

    public User(String username, String email, String password, UserRole role, AuthProvider authProvider) {
        this(null, username, email, password, role, authProvider, null, null, null);
    }

    public String profileImageUrl(ProfileImageType type) {
        return switch (type) {
            case AVATAR -> avatarUrl;
            case PLAYMATE -> playmateUrl;
            case SLEEVES -> sleevesUrl;
        };
    }

    public User withProfileImage(ProfileImageType type, String imageUrl) {
        return switch (type) {
            case AVATAR -> new User(id, username, email, password, role, provider, imageUrl, playmateUrl, sleevesUrl);
            case PLAYMATE -> new User(id, username, email, password, role, provider, avatarUrl, imageUrl, sleevesUrl);
            case SLEEVES -> new User(id, username, email, password, role, provider, avatarUrl, playmateUrl, imageUrl);
        };
    }
}
