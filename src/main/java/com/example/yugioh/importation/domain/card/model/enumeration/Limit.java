package com.example.yugioh.importation.domain.card.model.enumeration;

import lombok.Getter;

import java.util.Locale;
import java.util.Optional;

@Getter
public enum Limit {
    FORBIDDEN(0, "FORBIDDEN"),
    LIMITED(1, "LIMITED"),
    SEMI_LIMITED(2, "SEMI_LIMITED"),
    NO_LIMITED(3, "NO_LIMITED");

    private final int nbCardCopies;
    private final String limitName;

    Limit(int nbCopies, String limitName) {
        this.nbCardCopies = nbCopies;
        this.limitName = limitName;
    }

    public boolean allows(int nbCopies) {
        return nbCopies <= nbCardCopies;
    }

    /**
     * Parses a banlist value as returned by the YGOPRODeck API
     * ("Forbidden", "Limited", "Semi-Limited", ...).
     */
    public static Optional<Limit> from(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }

        String normalized = value.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);

        try {
            return Optional.of(valueOf(normalized));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }
}
