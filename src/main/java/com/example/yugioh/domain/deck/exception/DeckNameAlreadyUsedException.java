package com.example.yugioh.domain.deck.exception;

public class DeckNameAlreadyUsedException extends RuntimeException {
    public DeckNameAlreadyUsedException(String name) {
        super("A deck named '" + name + "' already exists");
    }
}
