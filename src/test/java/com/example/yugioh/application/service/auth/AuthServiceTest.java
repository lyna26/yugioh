package com.example.yugioh.application.service.auth;

import com.example.yugioh.application.port.out.auth.PasswordHasherPort;
import com.example.yugioh.application.port.out.user.UserRepositoryPort;
import com.example.yugioh.domain.user.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.example.yugioh.domain.auth.model.AuthProvider.LOCAL;
import static com.example.yugioh.domain.user.model.UserRole.PLAYER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepositoryPort userRepository;

    @Mock
    private PasswordHasherPort passwordHasherPort;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserSuccessfully() {
        // Given
        String username = "PlayerOne";
        String email = "player@test.com";
        String password = "Password123!";
        String passwordHash = "hashed-password";

        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(passwordHasherPort.hash(password)).thenReturn(passwordHash);

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User result = authService.register(
                username, email, password, password
        );

        // Then
        verify(passwordHasherPort).hash(password);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals(username, savedUser.username());
        assertEquals(email, savedUser.email());
        assertEquals(passwordHash, savedUser.password());
        assertEquals(PLAYER, savedUser.role());
        assertEquals(LOCAL, savedUser.provider());

        assertEquals(savedUser, result);
    }

    @Test
    void shouldThrowExceptionWhenPasswordsDoNotMatch() {
        // Given
        String username = "PlayerOne";
        String email = "player@test.com";
        String password = "Password123!";
        String confirmationPassword = "DifferentPassword!";

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(
                        username,
                        email,
                        password,
                        confirmationPassword
                )
        );
        verifyNoInteractions(userRepository, passwordHasherPort);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Given
        String username = "PlayerOne";
        String email = "player@test.com";
        String password = "Password123!";


        when(userRepository.existsByEmail(email)).thenReturn(true);

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(
                        username,
                        email,
                        password,
                       password
                )
        );

        verify(userRepository).existsByEmail(email);
        verify(userRepository, never()).existsByUsername(anyString());
        verifyNoInteractions(passwordHasherPort);
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {
        // Given
        String username = "PlayerOne";
        String email = "player@test.com";
        String password = "Password123!";

        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.existsByUsername(username)).thenReturn(true);

        // When & Then
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(
                        username,
                        email,
                        password,
                        password
                )
        );

        verify(userRepository).existsByEmail(email);
        verify(userRepository).existsByUsername(username);
        verifyNoInteractions(passwordHasherPort);
        verify(userRepository, never()).save(any());
    }
}
