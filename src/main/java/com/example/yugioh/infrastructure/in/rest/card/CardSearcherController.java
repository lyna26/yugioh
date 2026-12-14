package com.example.yugioh.infrastructure.in.rest.card;

import com.example.yugioh.application.port.out.card.CardRepositoryPort;
import com.example.yugioh.infrastructure.in.rest.card.CardResponseMapper;
import com.example.yugioh.infrastructure.in.rest.card.dto.response.CardResponseDTO;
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
