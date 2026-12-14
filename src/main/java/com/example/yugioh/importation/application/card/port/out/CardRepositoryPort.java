package com.example.yugioh.importation.application.card.port.out;

import com.example.yugioh.importation.domain.card.model.Card;

import java.util.List;
import java.util.Optional;

public interface CardRepositoryPort {
    void upsertAll(List<Card> cards);

    Optional<Card> findById(Long id);

    List<Card> findByNameContainingIgnoreCase(String name);
}
