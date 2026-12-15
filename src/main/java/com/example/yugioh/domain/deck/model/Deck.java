package com.example.yugioh.domain.deck.model;

import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.domain.deck.exception.CardNotFoundInDeckException;
import com.example.yugioh.domain.deck.model.enumeration.DeckSectionType;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

public record Deck(
        Long id,
        Long userId,
        String name,
        List<DeckSection> deckSections
) {

    public Deck{
        Objects.requireNonNull(name, "Deck name cannot be null");

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                    "Deck name cannot be blank"
            );
        }

        Objects.requireNonNull(deckSections, "Deck sections cannot be null");

        deckSections = List.copyOf(deckSections);

        if (deckSections.isEmpty()){
            deckSections = Arrays.stream(DeckSectionType.values())
                    .map(DeckSection::new)
                    .toList();
        }

        List<DeckSection> finalDeckSections = deckSections;
        boolean hasAllSections = Arrays.stream(DeckSectionType.values())
                .allMatch(type -> finalDeckSections.stream()
                        .filter(section -> section.type() == type)
                        .count() == 1);

        if (!hasAllSections || deckSections.size() != DeckSectionType.values().length) {
            throw new IllegalArgumentException(
                    "A deck must contain exactly one section of each type"
            );
        }

        deckSections = deckSections.stream()
                .sorted(Comparator.comparingInt(section -> section.type().ordinal()))
                .toList();
    }

    public Deck(String name) {
        this(null, null, name, List.of());
    }

    public Deck(Long userId, String name) {
        this(null, userId, name, List.of());
    }

    public Deck(Long id, String name, List<DeckSection> deckSections) {
        this(id, null, name, deckSections);
    }

    public DeckSection getSection(DeckSectionType type) {
        return deckSections.stream()
                .filter(section -> section.type() == type)
                .findFirst()
                .orElseThrow();
    }

    public Deck removeCard(Card card, DeckSectionType sectionType) {
        return updateSection(
                sectionType,
                section -> section.removeCard(card)
        );
    }

    public Deck addCard(Card card, DeckSectionType sectionType) {
        return updateSection(
                sectionType,
                section -> section.addCard(card)
        );
    }

    /**
     * Removes a card from the first section that contains it.
     * Used when the section is unknown (e.g. removeCard endpoint).
     */
    public Deck removeCard(Card card) {
        Objects.requireNonNull(card);

        return deckSections.stream()
                .filter(section -> section.contains(card))
                .findFirst()
                .map(section -> updateSection(
                        section.type(),
                        target -> target.removeCard(card)
                ))
                .orElseThrow(() -> new CardNotFoundInDeckException(card.id()));
    }

    /**
     * Returns a new deck with the cards of every section shuffled.
     */
    public Deck shuffle() {
        List<DeckSection> shuffled = deckSections.stream()
                .map(section -> section.shuffle())
                .toList();

        return new Deck(id, userId, name, shuffled);
    }

    /**
     * Returns a new deck with the cards of every section sorted by name.
     */
    public Deck sortCards() {
        List<DeckSection> sorted = deckSections.stream()
                .map(section -> section.sortCards())
                .toList();

        return new Deck(id, userId, name, sorted);
    }

    /**
     * Returns a new deck with every section emptied.
     */
    public Deck clear() {
        List<DeckSection> cleared = deckSections.stream()
                .map(section -> section.empty())
                .toList();

        return new Deck(id, userId, name, cleared);
    }

    private Deck updateSection(
            DeckSectionType type,
            UnaryOperator<DeckSection> operation
    ) {
        List<DeckSection> updatedSections = deckSections.stream()
                .map(section -> section.type() == type
                        ? operation.apply(section)
                        : section)
                .toList();

        return new Deck(id, userId, name, updatedSections);
    }
}
