package com.example.yugioh.importation.infrastructure.in.rest;

import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.domain.deck.model.DeckSection;
import com.example.yugioh.importation.domain.deck.model.DeckValidator;
import com.example.yugioh.importation.domain.deck.model.ValidationResult;
import com.example.yugioh.importation.domain.deck.model.Violation;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.CardResponseDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.DeckResponseDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.DeckSectionResponseDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.ViolationResponseDTO;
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
