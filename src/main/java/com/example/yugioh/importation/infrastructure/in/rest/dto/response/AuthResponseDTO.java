package com.example.yugioh.importation.infrastructure.in.rest.dto.response;

public record AuthResponseDTO(
        String accessToken,
        String refreshToken,
        UserResponseDTO user
) {}
