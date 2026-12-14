package com.example.yugioh.application.port.in.deck;

import com.example.yugioh.domain.deck.model.Deck;

import java.util.List;

public interface BuildDeckUseCase {
    Deck create(final String name, final Long userId);

    void delete(Long deckId, final Long userId);

    List<Deck> findAllByUserId(final Long userId);

    Deck rename(Long deckId, String newName, final Long userId);

    Deck findById(Long deckId, final Long userId);
}
