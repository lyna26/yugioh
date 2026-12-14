package com.example.yugioh.importation.domain.deck.model;


import com.example.yugioh.importation.domain.deck.DeckRule;

import java.util.List;

import static com.example.yugioh.importation.domain.deck.model.DeckRuleCode.CARD_NOT_ALLOWED;

public final class DeckContentRule implements DeckRule {
    @Override public List<Violation> check(Deck deck) {
        return deck.deckSections().stream()
                .flatMap(section -> section.cards().stream()
                        .filter(card -> !section.type().canHost(card))
                        .map(card -> new Violation(CARD_NOT_ALLOWED.name(),
                                "%s is refused because its type %s is not accepted in %s".formatted(card.name(), card.type(), section.type()))))
                .toList();
    }
}
