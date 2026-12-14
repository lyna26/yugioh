package com.example.yugioh.infrastructure.out.persistence.deck;

import com.example.yugioh.infrastructure.out.persistence.user.UserEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.GenerationType.AUTO;

@Entity
@Table(name = "DECK",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_deck_user_name",
                        columnNames = {"user_id", "name"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class DeckEntity {
    @Id
    @GeneratedValue(strategy = AUTO)
    private Long id;

    @Setter
    @Column(nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;


    @OneToMany( mappedBy = "deckEntity", cascade = ALL, orphanRemoval = true)
    private List<DeckSectionEntity> cardSections = new ArrayList<>();

    public DeckEntity(String name, UserEntity user){
        this.name = name;
        this.user = user;
    }

    /**
     * Mutable on purpose: Hibernate forbids replacing a managed collection
     * that has orphan removal enabled. Each section must keep referring to
     * this deck so the association is never lost.
     */
    public void setCardSections(List<DeckSectionEntity> cardSections) {
        this.cardSections.clear();

        if (cardSections == null) {
            return;
        }

        cardSections.forEach(section -> section.setDeckEntity(this));
        this.cardSections.addAll(cardSections);
    }
}