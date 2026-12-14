package com.example.yugioh.infrastructure.in.rest.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank
        @Email
        String email,

        @NotBlank
        String password
) {}