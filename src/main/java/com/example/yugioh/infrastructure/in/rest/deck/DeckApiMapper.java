package com.example.yugioh.infrastructure.in.rest.deck;

import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.domain.deck.model.DeckSection;
import com.example.yugioh.domain.deck.validation.DeckValidator;
import com.example.yugioh.domain.deck.validation.ValidationResult;
import com.example.yugioh.domain.deck.validation.Violation;
import com.example.yugioh.infrastructure.in.rest.card.CardResponseMapper;
import com.example.yugioh.infrastructure.in.rest.card.dto.response.CardResponseDTO;
import com.example.yugioh.infrastructure.in.rest.deck.dto.response.DeckResponseDTO;
import com.example.yugioh.infrastructure.in.rest.deck.dto.response.DeckSectionResponseDTO;
import com.example.yugioh.infrastructure.in.rest.deck.dto.response.ViolationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeckApiMapper {
    private final DeckValidator deckValidator;
    private final CardResponseMapper cardResponseMapper;

    public DeckResponseDTO toDTO(Deck deck) {
        ValidationResult validation = deckValidator.validate(deck);

        List<DeckSectionResponseDTO> sections = deck.deckSections().stream()
                .map(this::toSectionDTO)
                .toList();

        List<ViolationResponseDTO> violations = validation.violations().stream()
                .map(this::toViolationDTO)
                .toList();

        return new DeckResponseDTO(
                deck.id(),
                deck.name(),
                sections,
                violations
        );
    }

    private DeckSectionResponseDTO toSectionDTO(DeckSection section) {
        List<CardResponseDTO> cards = section.cards().stream()
                .map(cardResponseMapper::toDTO)
                .toList();

        return new DeckSectionResponseDTO(
                section.type().name(),
                cards
        );
    }

    private ViolationResponseDTO toViolationDTO(Violation violation) {
        return new ViolationResponseDTO(violation.code(), violation.message());
    }
}
