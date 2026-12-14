package com.example.yugioh.domain.deck.exception;

public class DeckNotFoundException extends RuntimeException {
    public DeckNotFoundException(Long deckId) {
        super("Deck " + deckId + " was not found");
    }
}
