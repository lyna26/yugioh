package com.example.yugioh.infrastructure.out.persistence.deck;


import com.example.yugioh.infrastructure.out.persistence.card.CardEntity;
import com.example.yugioh.domain.deck.model.enumeration.DeckSectionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.GenerationType.AUTO;

@Entity
@Table(name = "DECK_SECTION", uniqueConstraints = @UniqueConstraint(
        name = "uk_deck_section_deck_type",
        columnNames = {"deck_id", "type"}
))
@NoArgsConstructor
@Getter
@Setter
@Slf4j
public class DeckSectionEntity {
    @Id
    @GeneratedValue(strategy = AUTO)
    private Long id;

    @ManyToMany
    @JoinTable(
            name = "DECK_CARD",
            joinColumns = @JoinColumn(name = "section_id"),
            inverseJoinColumns = @JoinColumn(name = "card_id"))
    private final List<CardEntity> cards = new ArrayList<>();

    @Enumerated(STRING)
    @Column(nullable = false)
    private DeckSectionType type;

    @ManyToOne
    @JoinColumn(name = "deck_id", nullable = false)
    private DeckEntity deckEntity;

    public DeckSectionEntity(DeckSectionType type, List<CardEntity> cards) {
        this.type = type;
        if (cards != null) {
            this.cards.addAll(cards);
        }
    }

    public void setCards(List<CardEntity> cards) {
        this.cards.clear();
        if (cards != null) {
            this.cards.addAll(cards);
        }
    }
}
