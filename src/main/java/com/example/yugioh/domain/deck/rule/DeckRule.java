package com.example.yugioh.domain.deck.rule;


import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.validation.Violation;

import java.util.List;

@FunctionalInterface
public interface DeckRule {
    List<Violation> check(Deck deck);
}
