package com.example.yugioh.importation.infrastructure.in.rest.dto.response;

import java.util.List;

public record DeckSectionResponseDTO(
        String type,
        List<CardResponseDTO> cards
) {}
