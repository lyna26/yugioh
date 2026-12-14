package com.example.yugioh.domain.deck.rule;


import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.validation.Violation;

import java.util.List;

import static com.example.yugioh.domain.deck.rule.DeckRuleCode.SIZE_NOT_CORRECT;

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
