package com.example.yugioh.infrastructure.in.rest.deck;


import com.example.yugioh.application.port.in.deck.DeckActionUseCase;
import com.example.yugioh.domain.deck.model.Deck;
import com.example.yugioh.infrastructure.in.rest.deck.dto.request.DeckActionRequestDTO;
import com.example.yugioh.infrastructure.in.rest.deck.dto.response.DeckResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/deckbuilder")
public class DeckActionController {
    private final DeckActionUseCase deckActionUseCase;
    private final DeckApiMapper deckApiMapper;

    @PostMapping("/shuffle")
    public ResponseEntity<DeckResponseDTO> shuffle(
            @Valid @RequestBody DeckActionRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = deckActionUseCase.shuffleCards(request.deckId(), userId);

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }

    @PostMapping("/sort")
    public ResponseEntity<DeckResponseDTO> sort(
            @Valid @RequestBody DeckActionRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = deckActionUseCase.sortCards(request.deckId(), userId);

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }

    @PostMapping("/clear")
    public ResponseEntity<DeckResponseDTO> clear(
            @Valid @RequestBody DeckActionRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = deckActionUseCase.clearCards(request.deckId(), userId);

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }

    @PostMapping("/save")
    public ResponseEntity<DeckResponseDTO> save(
            @Valid @RequestBody DeckActionRequestDTO request,
            @AuthenticationPrincipal Long userId
    ) {
        Deck deck = deckActionUseCase.saveDeck(request.deckId(), userId);

        return ResponseEntity.ok(deckApiMapper.toDTO(deck));
    }
}
