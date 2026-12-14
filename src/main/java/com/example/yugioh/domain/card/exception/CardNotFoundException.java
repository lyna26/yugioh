package com.example.yugioh.domain.card.exception;

public class CardNotFoundException extends RuntimeException {
    public CardNotFoundException(Long cardId) {
        super("Card " + cardId + " was not found");
    }
}
