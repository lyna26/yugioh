package com.example.yugioh.importation.user.domain.model;

import com.example.yugioh.importation.auth.domain.model.AuthProvider;
import lombok.Builder;

import java.util.Objects;

import static com.example.yugioh.importation.auth.domain.model.AuthProvider.LOCAL;


@Builder
public record User(
        Long id,
        String username,
        String email,
        String password,
        UserRole role,
        AuthProvider provider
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
        this(null, username, email, password, role, authProvider);
    }
}

