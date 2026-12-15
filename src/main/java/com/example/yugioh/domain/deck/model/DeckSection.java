package com.example.yugioh.domain.deck.model;

import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.domain.deck.exception.CardNotFoundInDeckException;
import com.example.yugioh.domain.deck.model.enumeration.DeckSectionType;

import java.util.*;


public record DeckSection(
        List<Card> cards,
        DeckSectionType type
){
    public DeckSection {
        Objects.requireNonNull(type,  "Section type cannot be null");

        Objects.requireNonNull(cards, "Cards cannot be null");

        cards = List.copyOf(cards);
    }


    public DeckSection(DeckSectionType type) {
        this(List.of(), type);
    }

    public int size(){
        return cards.size();
    }

    public int maxCard(){
        return type.getMaxCard();
    }

    public int minCard(){
        return type.getMinCard();
    }

    public boolean isFull() { return size() >= type.getMaxCard();}

    public boolean hasValidSize() {
        return size() >= minCard() && size() <= maxCard();
    }

    public DeckSection addCard(Card card) {
        Objects.requireNonNull(card);

        List<Card> updated = new ArrayList<>(cards);
        updated.add(card);
        return new DeckSection(updated, type);
    }

    /**
     * Removes a single copy of the given card. Ids are used when available so
     * that two instances loaded at different times are still considered equal.
     */
    public DeckSection removeCard(Card card) {
        Objects.requireNonNull(card);

        int index = indexOf(card);

        if (index < 0) {
            throw new CardNotFoundInDeckException(card.id());
        }

        List<Card> updated = new ArrayList<>(cards);
        updated.remove(index);

        return new DeckSection(updated, type);
    }

    public boolean contains(Card card) {
        return indexOf(card) >= 0;
    }

    private int indexOf(Card card) {
        for (int i = 0; i < cards.size(); i++) {
            Card current = cards.get(i);

            if (card.id() != null && Objects.equals(card.id(), current.id())) {
                return i;
            }

            if (card.id() == null && Objects.equals(card, current)) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Returns a new section with the same cards in random order.
     */
    public DeckSection shuffle() {
        List<Card> shuffled = new ArrayList<>(cards);
        Collections.shuffle(shuffled);
        return new DeckSection(shuffled, type);
    }

    /**
     * Returns a new section with the cards sorted by name.
     */
    public DeckSection sortCards() {
        List<Card> sorted = new ArrayList<>(cards);
        sorted.sort(
                Comparator.comparing(Card::name, Comparator.nullsFirst(Comparator.naturalOrder()))
        );
        return new DeckSection(sorted, type);
    }

    public DeckSection empty() { return new DeckSection(List.of(), type); }
}
