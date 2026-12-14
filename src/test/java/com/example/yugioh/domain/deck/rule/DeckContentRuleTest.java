package com.example.yugioh.domain.deck.rule;

import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.domain.card.model.enumeration.CardAttribute;
import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.model.enumeration.DeckSectionType;
import com.example.yugioh.domain.deck.validation.Violation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.yugioh.domain.deck.rule.DeckRuleCode.CARD_NOT_ALLOWED;
import static com.example.yugioh.domain.deck.model.enumeration.DeckSectionType.MAIN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


class DeckContentRuleTest {

    private final DeckContentRule rule = new DeckContentRule();

    @Test
    void shouldAcceptCardInMainDeckWhenTypeIsAllowed() {
        // Given
        Card card = createMonsterCard();
        Deck deck =  new Deck("test");
        deck = deck.addCard(card, MAIN);

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectCardInMainDeckWhenTypeIsNotAllowed() {
        // Given
        Card card = createCardWithType("Link Monster");
        Deck deck =  new Deck("test");
        deck = deck.addCard(card, MAIN);

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertEquals(1, violations.size());
        assertEquals(
                CARD_NOT_ALLOWED.name(),
                violations.getFirst().code()
        );
    }

    @Test
    void shouldAcceptCardInExtraDeckWhenTypeIsAllowed() {
        // Given
        Card card = createCardWithType("Link Monster");
        Deck deck =  new Deck("test");
        deck = deck.addCard(card, DeckSectionType.EXTRA);

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldReturnOneViolationForEachRejectedCard() {
        // Given
        Card card1 = createCardWithType("Link Monster");
        Card card2 = createCardWithType("Link Monster");

        Deck deck =  new Deck("test");
        deck = deck.addCard(card1, MAIN)
                .addCard(card2, MAIN);

        // When
        List<Violation> violations = rule.check(deck);

        // Then
        assertEquals(2, violations.size());
    }

    private Card createMonsterCard() {
        return createCardWithType("Effect Monster");
    }

    private Card createCardWithType(String type) {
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
                type,
                2,
                "->" ,1,2,
                CardAttribute.DARK.name(), 0
        );
    }
}