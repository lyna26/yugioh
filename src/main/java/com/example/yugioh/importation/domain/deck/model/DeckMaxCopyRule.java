package com.example.yugioh.importation.domain.deck.model;


import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.card.model.enumeration.Limit;
import com.example.yugioh.importation.domain.deck.DeckRule;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.example.yugioh.importation.domain.deck.model.DeckRuleCode.TOO_MANY_COPIES;

public final class DeckMaxCopyRule implements DeckRule {

    @Override
    public List<Violation> check(Deck deck) {
        Map<String, List<Card>> cardsByName = deck.deckSections().stream()
                .flatMap(section -> section.cards().stream())
                .collect(Collectors.groupingBy(this::cardKey));

        return cardsByName.values().stream()
                .map(this::toViolation)
                .flatMap(Optional::stream)
                .toList();
    }

    private String cardKey(Card card) {
        return card.name() != null ? card.name() : String.valueOf(card.id());
    }

    private Optional<Violation> toViolation(List<Card> cards) {
        Card card = cards.getFirst();

        Limit limit = Limit.from(card.banlistInfo()).orElse(Limit.NO_LIMITED);

        if (limit.allows(cards.size())) {
            return Optional.empty();
        }

        return Optional.of(new Violation(
                TOO_MANY_COPIES.name(),
                "Card %s: has %d copies (max %d)"
                        .formatted(card.name(), cards.size(), limit.getNbCardCopies())
        ));
    }
}
