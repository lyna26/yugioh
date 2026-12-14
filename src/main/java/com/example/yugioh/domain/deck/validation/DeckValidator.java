package com.example.yugioh.domain.deck.validation;


import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.rule.DeckRule;

import java.util.List;
import java.util.Objects;

public final class DeckValidator {

    private final List<DeckRule> rules;

    public DeckValidator(List<DeckRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public ValidationResult validate(Deck deck) {
        Objects.requireNonNull(deck);

        List<Violation> violations = rules.stream()
                .flatMap(rule -> rule.check(deck).stream())
                .toList();

        return new ValidationResult(violations);
    }
}