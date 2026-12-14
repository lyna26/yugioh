package com.example.yugioh.importation.domain.deck.model.enumeration;

import com.example.yugioh.importation.domain.card.model.Card;
import lombok.Getter;

import java.util.List;
import java.util.Locale;

@Getter
public enum DeckSectionType {
    MAIN(40, 60),
    EXTRA(0, 15),
    SIDE(0, 15);

    private static final List<String> EXTRA_DECK_MARKERS = List.of(
            "fusion",
            "synchro",
            "xyz",
            "link"
    );

    private final int minCard;
    private final int maxCard;

    DeckSectionType(int minCard, int maxCard) {
        this.minCard = minCard;
        this.maxCard = maxCard;
    }

    public boolean accepts(Card card) {
        if (!isPlayableCard(card)) {
            return false;
        }

        return this == (isExtraDeckMonster(card) ? EXTRA : MAIN);
    }

    /**
     * Whether the card may be stored in this section when the caller
     * explicitly targets it. Unlike {@link #accepts(Card)}, the side deck
     * accepts every playable card.
     */
    public boolean canHost(Card card) {
        return isPlayableCard(card) && (this == SIDE || accepts(card));
    }

    private static boolean isPlayableCard(Card card) {
        if (card == null || card.type() == null || card.type().isBlank()) {
            return false;
        }

        String type = card.type().toLowerCase(Locale.ROOT);

        return type.contains("monster") || type.contains("spell") || type.contains("trap");
    }

    private static boolean isExtraDeckMonster(Card card) {
        String type = card.type().toLowerCase(Locale.ROOT);

        return type.contains("monster")
                && EXTRA_DECK_MARKERS.stream().anyMatch(type::contains);
    }

    public static DeckSectionType forCard(Card card) {
        for (DeckSectionType sectionType : values()) {
            if (sectionType.accepts(card)) {
                return sectionType;
            }
        }

        throw new IllegalArgumentException(
                "Card %s cannot be added to any deck section"
                        .formatted(card != null ? card.name() : "null")
        );
    }
}
