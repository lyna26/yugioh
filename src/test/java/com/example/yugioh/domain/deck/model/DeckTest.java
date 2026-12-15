package com.example.yugioh.domain.deck.model;

import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.domain.deck.model.enumeration.DeckSectionType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeckTest {

    @Test
    void shouldSortCardsByNameInEachSection() {
        Deck deck = deckWithMainCards(
                card("Charlie"),
                card("Alpha"),
                card("Bravo")
        );

        Deck sorted = deck.sortCards();

        assertEquals(
                List.of("Alpha", "Bravo", "Charlie"),
                sorted.getSection(DeckSectionType.MAIN).cards().stream()
                        .map(Card::name)
                        .toList()
        );
    }

    @Test
    void shouldKeepSameCardsWhenShuffling() {
        Deck deck = deckWithMainCards(
                card("Charlie"),
                card("Alpha")
        );

        Deck shuffled = deck.shuffle();

        assertEquals(
                List.of("Alpha", "Charlie"),
                shuffled.getSection(DeckSectionType.MAIN).cards().stream()
                        .map(Card::name)
                        .sorted()
                        .toList()
        );
    }

    @Test
    void shouldEmptyAllSectionsWhenClearing() {
        Deck deck = deckWithMainCards(card("Alpha"));

        Deck cleared = deck.clear();

        assertTrue(cleared.getSection(DeckSectionType.MAIN).cards().isEmpty());
        assertTrue(cleared.getSection(DeckSectionType.EXTRA).cards().isEmpty());
        assertTrue(cleared.getSection(DeckSectionType.SIDE).cards().isEmpty());
    }

    private Deck deckWithMainCards(Card... cards) {
        DeckSection main = new DeckSection(List.of(cards), DeckSectionType.MAIN);
        DeckSection extra = new DeckSection(List.of(), DeckSectionType.EXTRA);
        DeckSection side = new DeckSection(List.of(), DeckSectionType.SIDE);

        return new Deck(1L, 1L, "Test", List.of(main, extra, side));
    }

    private Card card(String name) {
        return Card.builder()
                .id((long) name.hashCode())
                .name(name)
                .build();
    }
}
