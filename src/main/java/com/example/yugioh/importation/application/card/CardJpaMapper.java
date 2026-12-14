package com.example.yugioh.importation.application.card;

import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.card.model.CardImage;
import org.springframework.stereotype.Component;

@Component
public class CardJpaMapper {
    public CardEntity toCardEntity(Card card) {
        CardEntity cardEntity = CardEntity.builder()
                .id(card.id())
                .imageUrl(card.cardImage() != null ? card.cardImage().sourceUrl() : null)
                .imageUrlSmall(card.cardImage() != null ? card.cardImage().smallImageUrl() : null)
                .typeline(card.typeline())
                .name(card.name())
                .type(card.type())
                .description(card.description())
                .atk(card.atk())
                .def(card.def())
                .level(card.level())
                .scale(card.scale())
                .linkVal(card.linkVal())
                .race(card.race())
                .attribute(card.attribute())
                .frameType(card.frameType())
                .linkMarkers(card.linkMarkers())
                .banlistInfo(card.banlistInfo())
                .build();
        return cardEntity;
    }

    public Card toDomain(CardEntity cardEntity) {
        return Card.builder()
                .id(cardEntity.getId())
                .name(cardEntity.getName())
                .description(cardEntity.getDescription())
                .cardImage(new CardImage(cardEntity.getImageUrl(), cardEntity.getImageUrlSmall()))
                .race(cardEntity.getRace())
                .banlistInfo(cardEntity.getBanlistInfo())
                .frameType(cardEntity.getFrameType())
                .typeline(cardEntity.getTypeline())
                .level(cardEntity.getLevel())
                .type(cardEntity.getType())
                .linkVal(cardEntity.getLinkVal())
                .linkMarkers(cardEntity.getLinkMarkers())
                .atk(cardEntity.getAtk())
                .def(cardEntity.getDef())
                .attribute(cardEntity.getAttribute())
                .scale(cardEntity.getScale())
                .build();
    }
}