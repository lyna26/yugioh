package com.example.yugioh.domain.deck.rule;

import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.domain.card.model.enumeration.CardAttribute;
import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.validation.Violation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.yugioh.domain.deck.model.enumeration.DeckSectionType.EXTRA;
import static com.example.yugioh.domain.deck.model.enumeration.DeckSectionType.MAIN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


class DeckSizeRuleTest {

    private final DeckSizeRule rule = new DeckSizeRule();

    @Test
    void shouldRejectMainDeckWithLessThan40Cards() {
        // Given
        Deck deck =  new Deck("test");

        for (int i = 0; i < 39; i++) {
            deck = deck.addCard(testCard(), MAIN);
        }

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().message().contains("39"));
    }

    @Test
    void shouldAcceptMainDeckWithExactly40Cards() {
        // Given
        Deck deck =  new Deck("test");

        for (int i = 0; i < 40; i++) {
            deck = deck.addCard(testCard(), MAIN);
        }

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldAcceptMainDeckWithExactly60Cards() {
        // Given
        Deck deck = new Deck("test");

        for (int i = 0; i < 60; i++) {
            deck = deck.addCard(testCard(), MAIN);
        }

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectExtraDeckWithMoreThan15Cards() {
        // Given
        Deck deck =  new Deck("test");

        for (int i = 0; i < 40; i++) {
            deck = deck.addCard(testCard(), MAIN);
        }

        for (int i = 0; i < 16; i++) {
            deck = deck.addCard(testCard(), EXTRA);
        }

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().message().contains("16"));
    }

    @Test
    void shouldAcceptEmptySideDeck() {
        // Given
       Deck deck =  new Deck("test");

        for (int i = 0; i < 40; i++) {
            deck = deck.addCard(testCard(), MAIN);
        }

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertTrue(violations.isEmpty());
    }

    private Card testCard() {
        // À adapter à la signature exacte de ton record Card.



        return new Card(
                1L,
                "Test Card",
                "Test description",
                null,
                "Warrior",
                null,
                "effect",
                null,
                3,
                "type",
                2,
                "->" ,1,2,
                CardAttribute.DARK.name(), 0
        );
    }
}