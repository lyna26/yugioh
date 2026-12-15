package com.example.yugioh.application.port.in.deck;

import com.example.yugioh.domain.deck.model.Deck;

public interface DeckActionUseCase {
    Deck shuffleCards(Long deckId, Long userId);

    Deck sortCards(Long deckId, Long userId);

    Deck clearCards(Long deckId, Long userId);

    Deck saveDeck(Long deckId, Long userId);
}
