package com.example.yugioh.importation.application.card;

public class CardNotFoundException extends RuntimeException {
    public CardNotFoundException(Long cardId) {
        super("Card " + cardId + " was not found");
    }
}
