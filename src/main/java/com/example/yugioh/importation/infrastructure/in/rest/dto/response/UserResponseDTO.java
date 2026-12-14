package com.example.yugioh.importation.infrastructure.in.rest.dto.response;

import com.example.yugioh.importation.user.domain.model.UserRole;

public record UserResponseDTO (
        Long id,
        String username,
        String email,
        UserRole role
) {}
