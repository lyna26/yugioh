package com.example.yugioh.importation.infrastructure.out.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;


@ExtendWith(MockitoExtension.class)
class BCryptPasswordHasherAdapterTest {

    private final PasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder(12);

    private final BCryptPasswordHasherAdapter adapter =
            new BCryptPasswordHasherAdapter(passwordEncoder);

    @Test
    void shouldHashPassword() {

        // Given
        String password = "MySecurePassword123!";

        // When
        String hash = adapter.hash(password);

        // Then
        assertThat(hash).isNotEqualTo(password);
        assertThat(passwordEncoder.matches(password, hash))
                .isTrue();
    }

    @Test
    void shouldReturnTrueWhenPasswordMatches() {

        // Given
        String password = "MySecurePassword123!";
        String hash = adapter.hash(password);

        // When
        boolean result = adapter.matches(password, hash);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void shouldReturnFalseWhenPasswordDoesNotMatch() {

        // Given
        String hash = adapter.hash("MySecurePassword123!");

        // When
        boolean result = adapter.matches(
                "WrongPassword123!",
                hash
        );

        // Then
        assertThat(result).isFalse();
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        // Given
        String password = "MySecurePassword123!";

        // When
        String firstHash = adapter.hash(password);
        String secondHash = adapter.hash(password);

        // Then
        assertThat(firstHash)
                .isNotEqualTo(secondHash);

        assertThat(adapter.matches(password, firstHash)).isTrue();
        assertThat(adapter.matches(password, secondHash)).isTrue();
    }
}