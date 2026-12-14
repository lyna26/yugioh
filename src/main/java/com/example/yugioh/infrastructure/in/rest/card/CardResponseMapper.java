package com.example.yugioh.infrastructure.in.rest.card;

import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.infrastructure.in.rest.card.dto.response.CardResponseDTO;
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
