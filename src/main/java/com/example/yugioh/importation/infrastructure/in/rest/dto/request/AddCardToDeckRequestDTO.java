package com.example.yugioh.importation.infrastructure.in.rest.dto.request;

import com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType;
import jakarta.validation.constraints.NotNull;

public record AddCardToDeckRequestDTO(
        @NotNull(message = "Deck id is required")
        Long deckId,

        @NotNull(message = "Card id is required")
        Long cardId,

        // Optional: when omitted the section is derived from the card type.
        DeckSectionType section
) {}
