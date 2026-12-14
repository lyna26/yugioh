package com.example.yugioh.importation.infrastructure.in.rest.controller;

import com.example.yugioh.importation.application.port.in.CardSectionBuilderUseCase;
import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.infrastructure.in.rest.DeckApiMapper;
import com.example.yugioh.importation.infrastructure.in.rest.dto.request.AddCardToDeckRequestDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.request.RemoveCardFromDeckRequestDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.DeckResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/deckbuilder")
@RequiredArgsConstructor
public class DeckSectionController {
    private final CardSectionBuilderUseCase cardSectionBuilderUseCase;
    private final DeckApiMapper deckApiMapper;

    @PostMapping("/addCard")
    public ResponseEntity<DeckResponseDTO> addCardToDeck(
            @Valid @RequestBody AddCardToDeckRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = cardSectionBuilderUseCase.addCard(
                request.deckId(),
                userId,
                request.cardId(),
                request.section()
        );

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }

    @PostMapping("/removeCard")
    public ResponseEntity<DeckResponseDTO> removeCardFromDeck(
            @Valid @RequestBody RemoveCardFromDeckRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = cardSectionBuilderUseCase.removeCard(
                request.deckId(),
                userId,
                request.cardId()
        );

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }
}
