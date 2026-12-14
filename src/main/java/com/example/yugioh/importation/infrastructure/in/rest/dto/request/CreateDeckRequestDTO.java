package com.example.yugioh.importation.infrastructure.in.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDeckRequestDTO(
        @NotBlank(message = "Deck name is requiered")
        @Size(message = "Deck name must not exceed 100 characters", max = 100)
        String name
) {}
