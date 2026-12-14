package com.example.yugioh.importation.infrastructure;

import com.example.yugioh.importation.application.card.CardApiMapper;
import com.example.yugioh.importation.application.card.CardEntity;
import com.example.yugioh.importation.application.card.CardJpaRepository;
import com.example.yugioh.importation.application.deck.DeckSectionEntity;
import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.domain.deck.model.DeckSection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect")
@Import({
        DeckJpaAdapter.class,
        DeckJpaMapper.class,
        CardApiMapper.class,
        com.example.yugioh.importation.application.card.CardJpaMapper.class
})
class DeckJpaAdapterTest {

    @Autowired
    private DeckJpaAdapter deckRepository;

    @Autowired
    private DeckJpaRepository jpaDeckRepository;

    @Autowired
    private CardJpaRepository jpaCardRepository;

    @Test
    void shouldSaveDeckWithThreeEmptySections() {

        // Given
        Deck deck = new Deck("Mon premier deck");

        // When
        Deck savedDeck = deckRepository.save(deck);

        // Then
        assertThat(savedDeck.id()).isNotNull();
        assertThat(savedDeck.name()).isEqualTo("Mon premier deck");

        assertThat(savedDeck.deckSections())
                .hasSize(3);

        assertThat(savedDeck.deckSections())
                .extracting(DeckSection::type)
                .containsExactlyInAnyOrder(
                        MAIN,
                        EXTRA,
                        SIDE
                );
    }

    @Test
    void shouldUpdateExistingDeckWithoutChangingItsId() {

        // Given
        Deck deck = deckRepository.save(new Deck("Ancien nom"));

        Deck updatedDeck = new Deck(
                deck.id(),
                "Nouveau nom",
                deck.deckSections()
        );

        // When
        Deck result = deckRepository.save(updatedDeck);

        // Then
        assertThat(result.id()).isEqualTo(deck.id());
        assertThat(result.name()).isEqualTo("Nouveau nom");

        assertThat(jpaDeckRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldKeepSameSectionsWhenUpdatingDeck() {
        // Given
        Deck deck = deckRepository.save(new Deck("Mon deck"));

        List<Long> originalSectionIds = jpaDeckRepository
                .findById(deck.id())
                .orElseThrow()
                .getCardSections()
                .stream()
                .map(DeckSectionEntity::getId)
                .toList();

        // When
        deckRepository.save(
                new Deck(deck.id(), "Deck modifié", deck.deckSections())
        );

        // Then
        List<Long> updatedSectionIds = jpaDeckRepository
                .findById(deck.id())
                .orElseThrow()
                .getCardSections()
                .stream()
                .map(DeckSectionEntity::getId)
                .toList();

        assertThat(updatedSectionIds)
                .containsExactlyInAnyOrderElementsOf(originalSectionIds);
    }

    @Test
    void shouldPersistCardsInTheirSections() {

        // Given
        Card card = persistCard(100L, "Dark Magician", "Effect Monster");

        Deck deck = new Deck("Mon deck")
                .addCard(card, MAIN);

        // When
        Deck savedDeck = deckRepository.save(deck);

        // Then
        assertThat(savedDeck.getSection(MAIN).cards())
                .extracting(Card::id)
                .containsExactly(100L);

        DeckSectionEntity mainSection = jpaDeckRepository
                .findById(savedDeck.id())
                .orElseThrow()
                .getCardSections()
                .stream()
                .filter(section -> section.getType() == MAIN)
                .findFirst()
                .orElseThrow();

        assertThat(mainSection.getCards())
                .extracting(CardEntity::getId)
                .containsExactly(100L);
    }

    @Test
    void shouldRemoveCardFromItsSection() {

        // Given
        Card card = persistCard(100L, "Dark Magician", "Effect Monster");

        Deck deck = deckRepository.save(
                new Deck("Mon deck")
                        .addCard(card, MAIN)
        );

        // When
        Deck updatedDeck = deckRepository.save(deck.removeCard(card));

        // Then
        assertThat(updatedDeck.getSection(MAIN).size()).isZero();

        DeckSectionEntity mainSection = jpaDeckRepository
                .findById(updatedDeck.id())
                .orElseThrow()
                .getCardSections()
                .stream()
                .filter(section -> section.getType() == MAIN)
                .findFirst()
                .orElseThrow();

        assertThat(mainSection.getCards()).isEmpty();
    }

    private Card persistCard(Long id, String name, String type) {
        jpaCardRepository.save(CardEntity.builder()
                .id(id)
                .name(name)
                .type(type)
                .build());

        return Card.builder()
                .id(id)
                .name(name)
                .type(type)
                .build();
    }
}