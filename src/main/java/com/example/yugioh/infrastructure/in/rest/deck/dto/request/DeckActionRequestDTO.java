package com.example.yugioh.infrastructure.in.rest.deck.dto.request;

import jakarta.validation.constraints.NotNull;

public record DeckActionRequestDTO(
        @NotNull(message = "Deck id is required")
        Long deckId
) {}
