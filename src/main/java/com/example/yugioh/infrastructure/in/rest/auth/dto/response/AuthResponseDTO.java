package com.example.yugioh.infrastructure.in.rest.auth.dto.response;

public record AuthResponseDTO(
        String accessToken,
        String refreshToken,
        UserResponseDTO user
) {}
