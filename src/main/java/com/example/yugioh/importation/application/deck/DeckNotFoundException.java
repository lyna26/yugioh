package com.example.yugioh.importation.application.deck;

public class DeckNotFoundException extends RuntimeException {
    public DeckNotFoundException(Long deckId) {
        super("Deck " + deckId + " was not found");
    }
}
