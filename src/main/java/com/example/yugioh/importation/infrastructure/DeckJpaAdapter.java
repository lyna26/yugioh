package com.example.yugioh.importation.infrastructure;

import com.example.yugioh.importation.application.card.CardEntity;
import com.example.yugioh.importation.application.card.CardJpaRepository;
import com.example.yugioh.importation.application.deck.DeckEntity;
import com.example.yugioh.importation.application.deck.DeckNotFoundException;
import com.example.yugioh.importation.application.deck.DeckRepositoryPort;
import com.example.yugioh.importation.application.deck.DeckSectionEntity;
import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.domain.deck.model.DeckSection;
import com.example.yugioh.importation.domain.deck.model.enumeration.DeckSectionType;
import com.example.yugioh.importation.user.infrastructure.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Transactional
public class DeckJpaAdapter implements DeckRepositoryPort {
    private final DeckJpaRepository deckJpaRepository;
    private final DeckJpaMapper deckJpaMapper;
    private final CardJpaRepository cardJpaRepository;
    private final UserJpaRepository userJpaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Deck> findAllByUserId(Long userId) {
        return deckJpaRepository
                .findAllByUserId(userId)
                .stream()
                .map(deckJpaMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Deck> findByIdAndUserId(
            Long deckId,
            Long userId
    ) {
        return deckJpaRepository
                .findByIdAndUserId(deckId, userId)
                .map(deckJpaMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndUserId(
            String name,
            Long userId
    ) {
        return deckJpaRepository.existsByNameAndUserId(name, userId);
    }

    @Override
    public void deleteByIdAndUserId(
            Long deckId,
            Long userId
    ) {
        deckJpaRepository.deleteByIdAndUserId(
                deckId,
                userId
        );
    }

    @Override
    public int rename(Long deckId, String newName, Long userId) {
        return deckJpaRepository.rename(deckId, newName, userId);
    }

    @Override
    public Deck save(Deck deck) {
        DeckEntity entity = deck.id() != null
                ? deckJpaRepository.findById(deck.id())
                .orElseThrow(() -> new DeckNotFoundException(deck.id()))
                : new DeckEntity(deck.name(), null);

        entity.setName(deck.name());

        if (deck.userId() != null) {
            entity.setUser(
                    userJpaRepository.findById(deck.userId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "User not found: " + deck.userId()
                            ))
            );
        }

        syncSections(entity, deck);

        return deckJpaMapper.toDomain(deckJpaRepository.save(entity));
    }

    private void syncSections(DeckEntity entity, Deck deck) {
        Map<DeckSectionType, DeckSectionEntity> existing = entity.getCardSections().stream()
                .collect(Collectors.toMap(DeckSectionEntity::getType, Function.identity()));

        List<DeckSectionEntity> managed = new ArrayList<>();

        for (DeckSection section : deck.deckSections()) {
            DeckSectionEntity current = existing.get(section.type());

            if (current == null) {
                current = new DeckSectionEntity(
                        section.type(),
                        toCardReferences(section.cards())
                );
                current.setDeckEntity(entity);
            } else {
                current.setCards(toCardReferences(section.cards()));
            }

            managed.add(current);
        }

        entity.setCardSections(managed);
    }

    /**
     * Cards already exist in the database, so managed references are used
     * instead of detached entities rebuilt from the domain objects.
     */
    private List<CardEntity> toCardReferences(List<Card> cards) {
        return cards.stream()
                .map(card -> cardJpaRepository.getReferenceById(card.id()))
                .toList();
    }
}
