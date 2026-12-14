package com.example.yugioh.importation.application.deck;

import com.example.yugioh.importation.application.card.CardNotFoundException;
import com.example.yugioh.importation.application.card.port.out.CardRepositoryPort;
import com.example.yugioh.importation.application.port.in.CardSectionBuilderUseCase;
import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.deck.model.CardNotFoundInDeckException;
import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CardSectionBuilderService implements CardSectionBuilderUseCase {
    private final DeckRepositoryPort deckRepositoryPort;
    private final CardRepositoryPort cardRepositoryPort;

    @Override
    public Deck addCard(Long deckId, Long userId, Long cardId, DeckSectionType sectionType) {
        Deck deck = deckRepositoryPort.findByIdAndUserId(deckId, userId).orElseThrow(() -> new DeckNotFoundException(deckId));

        Card card = cardRepositoryPort.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(cardId));

        DeckSectionType targetSection = sectionType != null
                ? sectionType
                : DeckSectionType.forCard(card);

        if (!targetSection.canHost(card)) {
            throw new IllegalArgumentException(
                    "Card %s cannot be added to the %s section"
                            .formatted(card.name(), targetSection)
            );
        }

        return deckRepositoryPort.save(deck.addCard(card, targetSection));
    }

    @Override
    public Deck removeCard(Long deckId, Long userId, Long cardId) {
        Deck deck = deckRepositoryPort.findByIdAndUserId(deckId, userId).orElseThrow(() -> new DeckNotFoundException(deckId));

        Card card = deck.deckSections().stream()
                .flatMap(section -> section.cards().stream())
                .filter(cardInDeck -> cardId.equals(cardInDeck.id()))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundInDeckException(cardId));

        return deckRepositoryPort.save(deck.removeCard(card));
    }
}
