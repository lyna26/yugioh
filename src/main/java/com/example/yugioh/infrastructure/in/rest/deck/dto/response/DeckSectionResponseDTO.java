package com.example.yugioh.infrastructure.in.rest.deck.dto.response;

import com.example.yugioh.infrastructure.in.rest.card.dto.response.CardResponseDTO;

import java.util.List;

public record DeckSectionResponseDTO(
        String type,
        List<CardResponseDTO> cards
) {}
