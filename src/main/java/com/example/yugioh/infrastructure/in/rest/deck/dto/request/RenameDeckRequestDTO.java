package com.example.yugioh.infrastructure.in.rest.deck.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameDeckRequestDTO(
        @NotBlank(message = "Deck name is required")
        @Size(message = "Deck name must not exceed 100 characters", max = 100)
        String name
) {}
