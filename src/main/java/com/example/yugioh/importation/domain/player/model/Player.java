package com.example.yugioh.importation.domain.player.model;

import com.example.yugioh.importation.domain.deck.model.Deck;

import java.util.List;

public record Player(
        Long id,
        String username,
        String email,
        String password,
        List<Deck> decks) {

    public Player(String username, String email) {
        this(null, username, email, "", List.of());
    }
}

