package com.example.yugioh.application.port.out.card;

import com.example.yugioh.domain.card.model.Card;

import java.util.List;
import java.util.Optional;

public interface CardRepositoryPort {
    void upsertAll(List<Card> cards);

    Optional<Card> findById(Long id);

    List<Card> findByNameContainingIgnoreCase(String name);
}
