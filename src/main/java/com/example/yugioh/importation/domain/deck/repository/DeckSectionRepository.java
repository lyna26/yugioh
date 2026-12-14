package com.example.yugioh.importation.domain.deck.repository;

import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.deck.model.DeckSection;

import java.util.Optional;

public interface DeckSectionRepository {
    Optional<Card> findById(Long id);
    DeckSection save(DeckSection deck);
}
