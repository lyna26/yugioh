package com.example.yugioh.infrastructure.in.rest.deck.dto.response;

import java.util.List;

public record DeckResponseDTO(
        Long id,
        String name,
        List<DeckSectionResponseDTO> sections,
        List<ViolationResponseDTO> violations
) {}
