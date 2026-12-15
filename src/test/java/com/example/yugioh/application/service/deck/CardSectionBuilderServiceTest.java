package com.example.yugioh.application.service.deck;

import com.example.yugioh.application.port.out.card.CardRepositoryPort;
import com.example.yugioh.application.port.out.deck.DeckRepositoryPort;
import com.example.yugioh.domain.card.exception.CardNotFoundException;
import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.domain.deck.exception.CardNotFoundInDeckException;
import com.example.yugioh.domain.deck.exception.DeckNotFoundException;
import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.model.DeckSection;
import com.example.yugioh.domain.deck.model.enumeration.DeckSectionType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardSectionBuilderServiceTest {
    @Mock
    private DeckRepositoryPort deckRepositoryPort;

    @Mock
    private CardRepositoryPort cardRepositoryPort;

    @InjectMocks
    private CardSectionBuilderService cardSectionBuilderService;

    @Test
    void shouldAddMonsterToMainSection() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());
        Card card = card(10L, "Dark Magician", "Effect Monster");

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(cardRepositoryPort.findById(10L))
                .thenReturn(Optional.of(card));
        when(deckRepositoryPort.save(any(Deck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Deck updated = cardSectionBuilderService.addCard(1L, 42L, 10L, null);

        // Then
        assertEquals(1, updated.getSection(DeckSectionType.MAIN).size());
    }

    @Test
    void shouldAddSpellToMainSection() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());
        Card card = card(10L, "Monster Reborn", "Spell Card");

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(cardRepositoryPort.findById(10L))
                .thenReturn(Optional.of(card));
        when(deckRepositoryPort.save(any(Deck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Deck updated = cardSectionBuilderService.addCard(1L, 42L, 10L, null);

        // Then
        assertEquals(1, updated.getSection(DeckSectionType.MAIN).size());
        assertEquals(0, updated.getSection(DeckSectionType.SIDE).size());
    }

    @Test
    void shouldAddLinkMonsterToExtraSection() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());
        Card card = card(10L, "Decode Talker", "Link Monster");

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(cardRepositoryPort.findById(10L))
                .thenReturn(Optional.of(card));
        when(deckRepositoryPort.save(any(Deck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Deck updated = cardSectionBuilderService.addCard(1L, 42L, 10L, null);

        // Then
        assertEquals(1, updated.getSection(DeckSectionType.EXTRA).size());
        assertEquals(0, updated.getSection(DeckSectionType.MAIN).size());
    }

    @Test
    void shouldAddMonsterToSideSectionWhenExplicitlyRequested() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());
        Card card = card(10L, "Dark Magician", "Effect Monster");

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(cardRepositoryPort.findById(10L))
                .thenReturn(Optional.of(card));
        when(deckRepositoryPort.save(any(Deck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Deck updated = cardSectionBuilderService.addCard(
                1L, 42L, 10L, DeckSectionType.SIDE
        );

        // Then
        assertEquals(1, updated.getSection(DeckSectionType.SIDE).size());
        assertEquals(0, updated.getSection(DeckSectionType.MAIN).size());
    }

    @Test
    void shouldRejectExtraDeckMonsterInMainSectionWhenExplicit() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());
        Card card = card(10L, "Decode Talker", "Link Monster");

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(cardRepositoryPort.findById(10L))
                .thenReturn(Optional.of(card));

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> cardSectionBuilderService.addCard(
                        1L, 42L, 10L, DeckSectionType.MAIN
                )
        );

        verify(deckRepositoryPort, never()).save(any(Deck.class));
    }

    @Test
    void shouldThrowWhenTargetSectionIsFull() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of(
                new DeckSection(List.of(), DeckSectionType.MAIN),
                new DeckSection(List.of(), DeckSectionType.EXTRA),
                new DeckSection(fullSideCards(), DeckSectionType.SIDE)
        ));
        Card card = card(10L, "Dark Magician", "Effect Monster");

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(cardRepositoryPort.findById(10L))
                .thenReturn(Optional.of(card));

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> cardSectionBuilderService.addCard(
                        1L, 42L, 10L, DeckSectionType.SIDE
                )
        );

        verify(deckRepositoryPort, never()).save(any(Deck.class));
    }

    @Test
    void shouldThrowWhenCardDoesNotExist() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(cardRepositoryPort.findById(10L))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(
                CardNotFoundException.class,
                () -> cardSectionBuilderService.addCard(1L, 42L, 10L, null)
        );

        verify(deckRepositoryPort, never()).save(any(Deck.class));
    }

    @Test
    void shouldRemoveOneCopyOfCard() {
        // Given
        Card card = card(10L, "Dark Magician", "Effect Monster");
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of())
                .addCard(card, DeckSectionType.MAIN)
                .addCard(card, DeckSectionType.MAIN);

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(deckRepositoryPort.save(any(Deck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Deck updated = cardSectionBuilderService.removeCard(1L, 42L, 10L);

        // Then
        assertEquals(1, updated.getSection(DeckSectionType.MAIN).size());
    }

    @Test
    void shouldThrowWhenRemovingCardThatIsNotInDeck() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));

        // When & Then
        assertThrows(
                CardNotFoundInDeckException.class,
                () -> cardSectionBuilderService.removeCard(1L, 42L, 10L)
        );
    }

    @Test
    void shouldRemoveCardFromItsSection() {
        // Given
        Card card = card(10L, "Dark Magician", "Effect Monster");
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of())
                .addCard(card, DeckSectionType.MAIN);

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(deckRepositoryPort.save(any(Deck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Deck updated = cardSectionBuilderService.removeCard(1L, 42L, 10L);

        // Then
        assertFalse(updated.getSection(DeckSectionType.MAIN).contains(card));
    }

    @Test
    void shouldThrowWhenDeckDoesNotBelongToUser() {
        // Given
        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(
                DeckNotFoundException.class,
                () -> cardSectionBuilderService.addCard(1L, 42L, 10L, null)
        );
    }

    private Card card(Long id, String name, String type) {
        return Card.builder()
                .id(id)
                .name(name)
                .type(type)
                .build();
    }

    private List<Card> fullSideCards() {
        List<Card> cards = new ArrayList<>();

        for (int i = 0; i < DeckSectionType.SIDE.getMaxCard(); i++) {
            cards.add(card(100L + i, "Card " + i, "Effect Monster"));
        }

        return cards;
    }
}
