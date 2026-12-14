package com.example.yugioh.application.service.deck;

import com.example.yugioh.application.port.out.deck.DeckRepositoryPort;
import com.example.yugioh.domain.deck.exception.DeckNameAlreadyUsedException;
import com.example.yugioh.domain.deck.exception.DeckNotFoundException;
import com.example.yugioh.domain.deck.model.Deck;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeckBuilderServiceTest {
    @Mock
    private DeckRepositoryPort deckRepositoryPort;

    @InjectMocks
    private DeckBuilderService deckBuilderService;

    @Test
    void shouldReturnAllDecksOfAuthenticatedUser() {
        // Given
        Long userId = 42L;

        Deck deck1 = new Deck("Blue Eyes");
        Deck deck2 = new Deck("Dark Magician");

        when(deckRepositoryPort.findAllByUserId(userId))
                .thenReturn(List.of(deck1, deck2));

        // When
        List<Deck> result = deckBuilderService.findAllByUserId(userId);

        // Then
        assertEquals(2, result.size());
        assertEquals("Blue Eyes", result.get(0).name());
        assertEquals("Dark Magician", result.get(1).name());

        verify(deckRepositoryPort).findAllByUserId(userId);
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoDecks() {
        // Given
        Long userId = 42L;

        when(deckRepositoryPort.findAllByUserId(userId))
                .thenReturn(List.of());

        // When
        List<Deck> result = deckBuilderService.findAllByUserId(userId);

        // Then
        assertTrue(result.isEmpty());

        verify(deckRepositoryPort).findAllByUserId(userId);
    }

    @Test
    void shouldReturnDeckWithoutUpdateWhenRenamingToSameName() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));

        // When
        Deck result = deckBuilderService.rename(1L, "Mon deck", 42L);

        // Then
        assertEquals("Mon deck", result.name());
        verify(deckRepositoryPort, never()).rename(any(), any(), any());
    }

    @Test
    void shouldThrowWhenRenamingWithAnAlreadyUsedName() {
        // Given
        Deck deck = new Deck(1L, 42L, "Mon deck", List.of());

        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.of(deck));
        when(deckRepositoryPort.existsByNameAndUserId("Autre deck", 42L))
                .thenReturn(true);

        // When & Then
        assertThrows(
                DeckNameAlreadyUsedException.class,
                () -> deckBuilderService.rename(1L, "Autre deck", 42L)
        );
    }

    @Test
    void shouldThrowWhenDeckDoesNotBelongToUser() {
        // Given
        when(deckRepositoryPort.findByIdAndUserId(1L, 42L))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(
                DeckNotFoundException.class,
                () -> deckBuilderService.findById(1L, 42L)
        );
    }

    @Test
    void shouldSaveNormalizedNameWhenCreatingDeck() {
        // Given
        when(deckRepositoryPort.save(any(Deck.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Deck deck = deckBuilderService.create("  Blue Eyes  ", 42L);

        // Then
        ArgumentCaptor<Deck> captor = ArgumentCaptor.forClass(Deck.class);
        verify(deckRepositoryPort).save(captor.capture());

        assertEquals("Blue Eyes", captor.getValue().name());
        assertEquals(Long.valueOf(42L), captor.getValue().userId());
        assertEquals("Blue Eyes", deck.name());
    }
}
