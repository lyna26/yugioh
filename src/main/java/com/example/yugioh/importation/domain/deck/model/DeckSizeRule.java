package com.example.yugioh.importation.domain.deck.model;


import com.example.yugioh.importation.domain.deck.DeckRule;

import java.util.List;

import static com.example.yugioh.importation.domain.deck.model.DeckRuleCode.SIZE_NOT_CORRECT;

public final class DeckSizeRule implements DeckRule {
    @Override public List<Violation> check(Deck deck) {
        return deck.deckSections().stream()
                .filter(section -> !section.hasValidSize())
                .map(section -> new Violation(SIZE_NOT_CORRECT.name(),
                        "%s : %d cards (expected between %d and %d)".formatted(section.type(), section.size(),
                                section.minCard(), section.maxCard())))
                .toList();
    }
}
