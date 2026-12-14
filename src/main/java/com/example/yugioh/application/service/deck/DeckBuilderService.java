package com.example.yugioh.application.service.deck;


import com.example.yugioh.application.port.in.deck.BuildDeckUseCase;
import com.example.yugioh.application.port.out.deck.DeckRepositoryPort;
import com.example.yugioh.domain.deck.exception.DeckNameAlreadyUsedException;
import com.example.yugioh.domain.deck.exception.DeckNotFoundException;
import com.example.yugioh.domain.deck.model.Deck;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DeckBuilderService implements BuildDeckUseCase {
    private final DeckRepositoryPort deckRepositoryPort;

    @Override
    @Transactional
    public Deck create(final String name, final Long userId) {
        String normalizedName = normalizeName(name);

        if (deckRepositoryPort.existsByNameAndUserId(normalizedName, userId)) {
            throw new DeckNameAlreadyUsedException(normalizedName);
        }

        return deckRepositoryPort.save(new Deck(userId, normalizedName));
    }

    @Override
    @Transactional
    public void delete(Long deckId, Long userId) {
        findById(deckId, userId);
        deckRepositoryPort.deleteByIdAndUserId(deckId, userId);
    }

    @Override
    public List<Deck> findAllByUserId(final Long userId) {
        return deckRepositoryPort.findAllByUserId(userId);
    }

    @Override
    @Transactional
    public Deck rename(Long deckId, String newName, Long userId) {
        String normalizedName = normalizeName(newName);

        Deck existingDeck = findById(deckId, userId);

        if (existingDeck.name().equals(normalizedName)) {
            return existingDeck;
        }

        if (deckRepositoryPort.existsByNameAndUserId(normalizedName, userId)) {
            throw new DeckNameAlreadyUsedException(normalizedName);
        }

        deckRepositoryPort.rename(deckId, normalizedName, userId);

        return findById(deckId, userId);
    }

    @Override
    public Deck findById(Long deckId, Long userId) {
        return deckRepositoryPort.findByIdAndUserId(deckId, userId)
                .orElseThrow(() -> new DeckNotFoundException(deckId));
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Deck name cannot be blank");
        }

        return name.trim();
    }
}
