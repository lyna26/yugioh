package com.example.yugioh.importation.application.deck;

import com.example.yugioh.importation.domain.deck.model.Deck;

import java.util.List;
import java.util.Optional;

public interface DeckRepositoryPort {
    List<Deck> findAllByUserId(Long userId);
    Optional<Deck> findByIdAndUserId(Long deckId, Long userId);
    boolean existsByNameAndUserId(String name, Long userId);
    void deleteByIdAndUserId(Long deckId, Long userId);
    int rename(Long deckId, String newName, Long userId);

    Deck save(Deck savedDeck);
}
