package com.example.yugioh.importation.domain.deck.model;

public class CardNotFoundInDeckException extends RuntimeException {
    public CardNotFoundInDeckException(Long id) {
        super("Card " + id + " was not found in deck");
    }
}
