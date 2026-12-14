package com.example.yugioh.domain.deck.rule;

import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.domain.card.model.enumeration.Limit;
import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.validation.Violation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.yugioh.domain.deck.rule.DeckRuleCode.TOO_MANY_COPIES;
import static com.example.yugioh.domain.deck.model.enumeration.DeckSectionType.EXTRA;
import static com.example.yugioh.domain.deck.model.enumeration.DeckSectionType.MAIN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeckMaxCopyRuleTest {

    private final DeckMaxCopyRule rule = new DeckMaxCopyRule();

    @Test
    void shouldAcceptUpToThreeCopiesOfAnUnlimitedCard() {
        Deck deck = deckWithCopies("Dark Magician", Limit.NO_LIMITED.getLimitName(), 3);

        assertTrue(rule.check(deck).isEmpty());
    }

    @Test
    void shouldRejectMoreThanThreeCopiesOfAnUnlimitedCard() {
        Deck deck = deckWithCopies("Dark Magician", Limit.NO_LIMITED.getLimitName(), 4);

        List<Violation> violations = rule.check(deck);

        assertEquals(1, violations.size());
        assertEquals(TOO_MANY_COPIES.name(), violations.getFirst().code());
        assertTrue(violations.getFirst().message().contains("4"));
    }

    @Test
    void shouldRejectMoreThanOneCopyOfALimitedCard() {
        Deck deck = deckWithCopies("Monster Reborn", "Limited", 2);

        List<Violation> violations = rule.check(deck);

        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().message().contains("max 1"));
    }

    @Test
    void shouldRejectMoreThanTwoCopiesOfASemiLimitedCard() {
        Deck deck = deckWithCopies("Semi Card", "Semi-Limited", 3);

        List<Violation> violations = rule.check(deck);

        assertEquals(1, violations.size());
        assertTrue(violations.getFirst().message().contains("max 2"));
    }

    @Test
    void shouldCountCopiesAcrossAllSections() {
        Card card = card("Dark Magician", Limit.NO_LIMITED.getLimitName());

        Deck deck = new Deck("test")
                .addCard(card, MAIN)
                .addCard(card, MAIN)
                .addCard(card, MAIN)
                .addCard(card, EXTRA);

        assertEquals(1, rule.check(deck).size());
    }

    @Test
    void shouldTreatMissingBanlistAsThreeCopiesMaximum() {
        Deck deck = deckWithCopies("Dark Magician", null, 4);

        assertEquals(1, rule.check(deck).size());
    }

    private Deck deckWithCopies(String name, String banlist, int copies) {
        Card card = card(name, banlist);
        Deck deck = new Deck("test");

        for (int i = 0; i < copies; i++) {
            deck = deck.addCard(card, MAIN);
        }

        return deck;
    }

    private Card card(String name, String banlist) {
        return Card.builder()
                .id(1L)
                .name(name)
                .type("Effect Monster")
                .banlistInfo(banlist)
                .build();
    }
}
