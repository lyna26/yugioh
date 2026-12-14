package com.example.yugioh.infrastructure.out.persistence.deck;

import com.example.yugioh.infrastructure.out.persistence.card.CardJpaMapper;
import com.example.yugioh.infrastructure.out.persistence.deck.DeckEntity;
import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.model.DeckSection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@RequiredArgsConstructor
@Component
public class DeckJpaMapper {
    private final CardJpaMapper cardJpaMapper;

    public Deck toDomain(DeckEntity deckEntity) {
        List<DeckSection> sections = deckEntity.getCardSections().stream()
                .map(section -> new DeckSection(
                        section.getCards().stream()
                                .map(cardJpaMapper::toDomain)
                                .toList(),
                        section.getType()
                ))
                .toList();

        Long userId = deckEntity.getUser() != null
                ? deckEntity.getUser().getId()
                : null;

        return new Deck(
                deckEntity.getId(),
                userId,
                deckEntity.getName(),
                sections
        );
    }
}
