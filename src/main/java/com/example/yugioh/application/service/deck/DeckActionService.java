package com.example.yugioh.application.service.deck;


import com.example.yugioh.application.port.in.deck.DeckActionUseCase;
import com.example.yugioh.application.port.out.deck.DeckRepositoryPort;
import com.example.yugioh.domain.deck.exception.DeckNotFoundException;
import com.example.yugioh.domain.deck.model.Deck;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeckActionService implements DeckActionUseCase {
    private final DeckRepositoryPort deckRepositoryPort;

    @Override
    @Transactional
    public Deck shuffleCards(Long deckId, Long userId) {
        Deck deck = findDeck(deckId, userId);

        return deckRepositoryPort.save(deck.shuffle());
    }

    @Override
    @Transactional
    public Deck sortCards(Long deckId, Long userId) {
        Deck deck = findDeck(deckId, userId);

        return deckRepositoryPort.save(deck.sortCards());
    }

    @Override
    @Transactional
    public Deck clearCards(Long deckId, Long userId) {
        Deck deck = findDeck(deckId, userId);

        return deckRepositoryPort.save(deck.clear());
    }

    @Override
    @Transactional
    public Deck saveDeck(Long deckId, Long userId) {
        Deck deck = findDeck(deckId, userId);

        return deckRepositoryPort.save(deck);
    }

    private Deck findDeck(Long deckId, Long userId) {
        return deckRepositoryPort.findByIdAndUserId(deckId, userId)
                .orElseThrow(() -> new DeckNotFoundException(deckId));
    }
}
