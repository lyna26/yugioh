package com.example.yugioh.importation.infrastructure.in.rest.dto.response;

import java.util.List;

public record DeckResponseDTO(
        Long id,
        String name,
        List<DeckSectionResponseDTO> sections,
        List<ViolationResponseDTO> violations
) {}
