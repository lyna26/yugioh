package com.example.yugioh.application.port.in.deck;

import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.model.enumeration.DeckSectionType;

public interface CardSectionBuilderUseCase {
    Deck addCard(Long deckId, final Long userId, Long cardId, DeckSectionType sectionType);

    Deck removeCard(Long deckId, final Long userId, Long cardId);
}
