package com.example.yugioh.application.service.auth;


import com.example.yugioh.application.port.in.auth.AuthUseCase;
import com.example.yugioh.application.port.out.auth.AccessTokenGeneratorPort;
import com.example.yugioh.application.port.out.auth.PasswordHasherPort;
import com.example.yugioh.application.port.out.auth.RefreshTokenRepositoryPort;
import com.example.yugioh.application.port.out.user.UserRepositoryPort;
import com.example.yugioh.domain.auth.exception.InvalidCredentialsException;
import com.example.yugioh.domain.auth.exception.InvalidRefreshTokenException;
import com.example.yugioh.domain.auth.model.RefreshToken;
import com.example.yugioh.domain.user.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static com.example.yugioh.domain.auth.model.AuthProvider.LOCAL;
import static com.example.yugioh.domain.user.model.UserRole.PLAYER;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements AuthUseCase {
    private final UserRepositoryPort userRepository;
    private final PasswordHasherPort passwordHasher;
    private final AccessTokenGeneratorPort accessTokenGenerator;
    private final RefreshTokenRepositoryPort refreshTokenRepository;

    @Override
    public AuthResult login(String email, String password) throws InvalidCredentialsException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (! passwordHasher.matches(password, user.password())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = accessTokenGenerator.generate(user);

        String rawRefreshToken = refreshTokenRepository.generate();

        String refreshTokenHash = refreshTokenRepository.hash(rawRefreshToken);

        Instant expiresAt = Instant.now()
                .plus(refreshTokenRepository.refreshTokenLifetime());

        RefreshToken refreshToken = RefreshToken.create(
                user.id(),
                refreshTokenHash,
                expiresAt
        );

        refreshTokenRepository.save(refreshToken);


        return new AuthResult(
                user,
                accessToken,
                rawRefreshToken
        );
    }

    @Override
    @Transactional
    public AuthResult refresh(String rawRefreshToken) {

        // 1. Vérifier la présence du token
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }

        // 2. Calculer son hash
        String tokenHash = refreshTokenRepository.hash(rawRefreshToken);

        // 3. Retrouver le refresh token en base
        RefreshToken currentToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(InvalidRefreshTokenException::new);

        // 4. Vérifier sa validité
        if (!currentToken.isValid()) {
            throw new InvalidRefreshTokenException();
        }

        Instant now = Instant.now();

        // 5. Révoquer atomiquement l'ancien token
        boolean revoked = refreshTokenRepository.revokeIfActive(
                tokenHash,
                now
        );

        if (!revoked) {
            throw new InvalidRefreshTokenException();
        }



        // 6. Retrouver l'utilisateur
        User user = userRepository.findById(currentToken.userId())
                .orElseThrow(InvalidRefreshTokenException::new);

        // 6. Générer un nouvel Access Token
        String accessToken = accessTokenGenerator.generate(user);

        // 7. Générer un nouveau Refresh Token
        String newRawRefreshToken = refreshTokenRepository.generate();

        String newTokenHash = refreshTokenRepository.hash(
                newRawRefreshToken
        );

        Instant expiresAt = Instant.now()
                .plus(refreshTokenRepository.refreshTokenLifetime());


        // 9. Enregistrer le nouveau token
        RefreshToken newRefreshToken = RefreshToken.create(
                user.id(),
                newTokenHash,
                expiresAt
        );

        refreshTokenRepository.save(newRefreshToken);

        // 10. Retourner le nouveau couple
        return new AuthResult(
                user,
                accessToken,
                newRawRefreshToken
        );
    }

    @Override
    public User register(String username, String email, String password, String confirmationPassword) {
        if (! password.equals(confirmationPassword)){
            throw new IllegalArgumentException("Passwords don't match");
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("This username is already taken");
        }

        String passwordHash = passwordHasher.hash(password);

        final User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordHash)
                .role(PLAYER)
                .provider(LOCAL)
                .build();

        User savedUser = userRepository.save(user);

        return savedUser;
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {

        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }

        String tokenHash = refreshTokenRepository.hash(rawRefreshToken);

        refreshTokenRepository.revokeIfActive(
                tokenHash,
                Instant.now()
        );}

    @Override
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    }
}
