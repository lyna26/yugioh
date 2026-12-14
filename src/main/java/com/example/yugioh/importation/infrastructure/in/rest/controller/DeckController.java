package com.example.yugioh.importation.infrastructure.in.rest.controller;


import com.example.yugioh.importation.application.port.in.BuildDeckUseCase;
import com.example.yugioh.importation.domain.deck.model.Deck;
import com.example.yugioh.importation.infrastructure.in.rest.DeckApiMapper;
import com.example.yugioh.importation.infrastructure.in.rest.dto.request.CreateDeckRequestDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.request.RenameDeckRequestDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.DeckResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/decks")
public class DeckController {
    private final BuildDeckUseCase buildDeckUseCase;
    private final DeckApiMapper deckApiMapper;

    @GetMapping
    public ResponseEntity<List<DeckResponseDTO>> getDecks(
            @AuthenticationPrincipal Long userId
    ) {
        List<DeckResponseDTO> response = buildDeckUseCase.findAllByUserId(userId)
                .stream()
                .map(deckApiMapper::toDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeckResponseDTO> getDeck(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = buildDeckUseCase.findById(id, userId);

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }

    @PostMapping
    public ResponseEntity<DeckResponseDTO> createDeck(
            @Valid @RequestBody CreateDeckRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = buildDeckUseCase.create(request.name(), userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(deckApiMapper.toDTO(deck));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeck(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId
    ) {
        buildDeckUseCase.delete(id, userId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeckResponseDTO> renameDeck(
            @PathVariable Long id,
            @Valid @RequestBody RenameDeckRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = buildDeckUseCase.rename(id, request.name(), userId);

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }
}
