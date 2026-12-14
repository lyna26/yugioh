package com.example.yugioh.domain.deck.exception;

public class CardNotFoundInDeckException extends RuntimeException {
    public CardNotFoundInDeckException(Long id) {
        super("Card " + id + " was not found in deck");
    }
}
