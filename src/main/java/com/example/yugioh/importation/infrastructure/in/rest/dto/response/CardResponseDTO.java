package com.example.yugioh.importation.infrastructure.in.rest.dto.response;

public record CardResponseDTO(
        Long id,
        String name,
        String description,
        String imageUrl,
        String imageUrlSmall,
        String race,
        String attribute,
        Integer level,
        Integer atk,
        Integer def,
        Integer scale,
        String type,
        String banlistInfo,
        Integer linkVal,
        String linkMarkers
) {}
