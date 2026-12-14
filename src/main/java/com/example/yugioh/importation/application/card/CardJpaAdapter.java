package com.example.yugioh.importation.application.card;

import com.example.yugioh.importation.application.card.port.out.CardRepositoryPort;
import com.example.yugioh.importation.domain.card.model.Card;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CardJpaAdapter implements CardRepositoryPort {

    private final CardJpaRepository cardJpaRepository;
    private final CardJpaMapper cardPersistenceMapper;

    @Override
    public void upsertAll(List<Card> cards) {

        if (cards == null || cards.isEmpty()) {
            return;
        }

        List<CardEntity> entities = cards.stream()
                .map(cardPersistenceMapper::toCardEntity)
                .toList();

        cardJpaRepository.saveAll(entities);
    }

    @Override
    public Optional<Card> findById(Long id) {
        return cardJpaRepository.findById(id)
                .map(cardPersistenceMapper::toDomain);
    }

    @Override
    public List<Card> findByNameContainingIgnoreCase(String name) {
        return cardJpaRepository.findTop60ByNameContainingIgnoreCase(name)
                .stream()
                .map(cardPersistenceMapper::toDomain)
                .toList();
    }
}