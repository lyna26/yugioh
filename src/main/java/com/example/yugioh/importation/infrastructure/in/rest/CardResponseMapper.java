package com.example.yugioh.importation.infrastructure.in.rest;

import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.CardResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class CardResponseMapper {
    public CardResponseDTO toDTO(Card card) {
        return new CardResponseDTO(
                card.id(),
                card.name(),
                card.description(),
                card.cardImage() != null ? card.cardImage().sourceUrl() : null,
                card.cardImage() != null ? card.cardImage().smallImageUrl() : null,
                card.race(),
                card.attribute(),
                card.level(),
                card.atk(),
                card.def(),
                card.scale(),
                card.type(),
                card.banlistInfo(),
                card.linkVal(),
                card.linkMarkers()
        );
    }
}
