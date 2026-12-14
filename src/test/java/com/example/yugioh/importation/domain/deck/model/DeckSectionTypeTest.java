package com.example.yugioh.importation.domain.deck.model;

import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType;
import org.junit.jupiter.api.Test;

import static com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType.EXTRA;
import static com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType.MAIN;
import static com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType.SIDE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeckSectionTypeTest {

    @Test
    void shouldAcceptMainDeckCardsInMainSection() {
        assertTrue(MAIN.accepts(card("Effect Monster")));
        assertTrue(MAIN.accepts(card("Normal Monster")));
        assertTrue(MAIN.accepts(card("Ritual Monster")));
        assertTrue(MAIN.accepts(card("Spell Card")));
        assertTrue(MAIN.accepts(card("Trap Card")));
    }

    @Test
    void shouldAcceptExtraDeckMonstersInExtraSection() {
        assertTrue(EXTRA.accepts(card("Fusion Monster")));
        assertTrue(EXTRA.accepts(card("Synchro Monster")));
        assertTrue(EXTRA.accepts(card("Xyz Monster")));
        assertTrue(EXTRA.accepts(card("Link Monster")));
    }

    @Test
    void shouldNotAcceptExtraDeckMonstersInMainSection() {
        assertFalse(MAIN.accepts(card("Fusion Monster")));
        assertFalse(MAIN.accepts(card("Synchro Monster")));
        assertFalse(MAIN.accepts(card("Xyz Monster")));
        assertFalse(MAIN.accepts(card("Link Monster")));
    }

    @Test
    void shouldNeverFillSideSectionAutomatically() {
        assertFalse(SIDE.accepts(card("Effect Monster")));
        assertFalse(SIDE.accepts(card("Spell Card")));
        assertFalse(SIDE.accepts(card("Trap Card")));
        assertFalse(SIDE.accepts(card("Link Monster")));
    }

    @Test
    void shouldLetSideSectionHostAnyPlayableCard() {
        assertTrue(SIDE.canHost(card("Effect Monster")));
        assertTrue(SIDE.canHost(card("Spell Card")));
        assertTrue(SIDE.canHost(card("Trap Card")));
        assertTrue(SIDE.canHost(card("Link Monster")));
        assertFalse(SIDE.canHost(card("Token")));
        assertFalse(SIDE.canHost(null));
    }

    @Test
    void shouldOnlyHostMatchingCardsInMainAndExtraSections() {
        assertTrue(MAIN.canHost(card("Effect Monster")));
        assertFalse(MAIN.canHost(card("Link Monster")));
        assertTrue(EXTRA.canHost(card("Link Monster")));
        assertFalse(EXTRA.canHost(card("Effect Monster")));
    }

    @Test
    void shouldRejectUnknownCardTypes() {
        assertFalse(MAIN.accepts(card("Token")));
        assertFalse(MAIN.accepts(card("")));
        assertFalse(MAIN.accepts(null));
    }

    @Test
    void shouldFindSectionForCard() {
        assertEquals(MAIN, DeckSectionType.forCard(card("Effect Monster")));
        assertEquals(MAIN, DeckSectionType.forCard(card("Spell Card")));
        assertEquals(EXTRA, DeckSectionType.forCard(card("Link Monster")));
    }

    @Test
    void shouldThrowWhenCardCannotBePlacedInAnySection() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DeckSectionType.forCard(card("Token"))
        );
    }

    private Card card(String type) {
        return Card.builder()
                .id(1L)
                .name("Test Card")
                .type(type)
                .build();
    }
}
