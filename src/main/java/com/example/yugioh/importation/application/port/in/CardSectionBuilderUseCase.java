package com.example.yugioh.importation.application.port.in;

import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType;

public interface CardSectionBuilderUseCase {
    Deck addCard(Long deckId, final Long userId, Long cardId, DeckSectionType sectionType);

    Deck removeCard(Long deckId, final Long userId, Long cardId);
}
