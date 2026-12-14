package com.example.yugioh.importation.domain.deck;


import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.domain.deck.model.Violation;

import java.util.List;

@FunctionalInterface
public interface DeckRule {
    List<Violation> check(Deck deck);
}
