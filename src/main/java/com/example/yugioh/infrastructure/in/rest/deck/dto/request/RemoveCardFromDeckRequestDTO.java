package com.example.yugioh.infrastructure.in.rest.deck.dto.request;

import jakarta.validation.constraints.NotNull;

public record RemoveCardFromDeckRequestDTO(
        @NotNull(message = "Deck id is required")
        Long deckId,

        @NotNull(message = "Card id is required")
        Long cardId
) {}
