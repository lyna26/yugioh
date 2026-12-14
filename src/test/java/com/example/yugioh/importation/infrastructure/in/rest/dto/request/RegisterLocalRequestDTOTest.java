package com.example.yugioh.importation.infrastructure.in.rest.dto.request;


import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterRequestDTOTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @Test
    void shouldAcceptValidRegisterRequest() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "player@test.com",
                "Password123!",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectInvalidFormatEmail() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "invalid-email",
                "Password123!",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("email")));
    }


    @Test
    void shouldRejectPasswordShorterThan12Characters() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                " ",
                "Abc123!",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("password")));
    }

    @Test
    void shouldRejectPasswordWithoutLowercaseLetter() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                " ",
                "MYPASSWORD123!",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("password")));
    }

    @Test
    void shouldRejectPasswordWithoutUppercaseLetter() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                " ",
                "mypassword123!",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("password")));
    }

    @Test
    void shouldRejectPasswordWithoutDigit() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                " ",
                "MyPasswordTest!",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("password")));
    }

    @Test
    void shouldRejectPasswordWithoutSpecialCharacter() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                " ",
                "MyPassword1234",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("password")));
    }

    @Test
    void shouldRejectPasswordContainingSpaces() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                " ",
                "MyPassword 123!",
                "Password123!"
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString()
                        .equals("password")));
    }

    @Test
    void shouldRejectNullFields() {
        // Given
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                null,
                null,
                null,
                null
        );

        // When
        Set<ConstraintViolation<RegisterLocalRequestDTO>> violations =
                validator.validate(request);

        // Then
        assertEquals(4, violations.size());
    }
}
