package com.example.yugioh.importation.application.deck;

public class DeckNameAlreadyUsedException extends RuntimeException {
    public DeckNameAlreadyUsedException(String name) {
        super("A deck named '" + name + "' already exists");
    }
}
