package com.example.yugioh.importation.infrastructure.in.rest.controller;

import com.example.yugioh.importation.application.card.port.out.CardRepositoryPort;
import com.example.yugioh.importation.infrastructure.in.rest.CardResponseMapper;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.CardResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cardSearcher")
public class CardSearcherController {
    private final CardRepositoryPort cardRepositoryPort;
    private final CardResponseMapper cardResponseMapper;

    @GetMapping
    public ResponseEntity<List<CardResponseDTO>> searchCardByName(
            @RequestParam("cardName") String cardName
    ) {
        if (cardName == null || cardName.isBlank()) {
            return ResponseEntity.ok(List.of());
        }

        List<CardResponseDTO> cards = cardRepositoryPort
                .findByNameContainingIgnoreCase(cardName.trim())
                .stream()
                .map(cardResponseMapper::toDTO)
                .toList();

        return ResponseEntity.ok(cards);
    }
}
