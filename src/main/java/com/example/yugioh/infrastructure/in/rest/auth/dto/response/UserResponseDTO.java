package com.example.yugioh.infrastructure.in.rest.auth.dto.response;

import com.example.yugioh.domain.user.model.UserRole;

public record UserResponseDTO (
        Long id,
        String username,
        String email,
        UserRole role,
        String avatarUrl,
        String playmateUrl,
        String sleevesUrl
) {}
