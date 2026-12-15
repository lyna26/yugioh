package com.example.yugioh.infrastructure.in.rest.auth;

import com.example.yugioh.application.service.auth.AuthResult;
import com.example.yugioh.application.service.auth.AuthService;
import com.example.yugioh.domain.auth.exception.InvalidCredentialsException;
import com.example.yugioh.domain.auth.exception.InvalidRefreshTokenException;
import com.example.yugioh.infrastructure.in.rest.cookie.RefreshTokenCookieFactory;
import com.example.yugioh.infrastructure.in.rest.auth.dto.request.LoginRequestDTO;
import com.example.yugioh.infrastructure.in.rest.auth.dto.request.RegisterLocalRequestDTO;
import com.example.yugioh.infrastructure.in.rest.auth.dto.response.AuthResponseDTO;
import com.example.yugioh.infrastructure.in.rest.auth.dto.response.UserResponseDTO;
import com.example.yugioh.domain.user.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpHeaders.SET_COOKIE;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@RequiredArgsConstructor
@RestController()
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserApiMapper userApiMapper;
    private final RefreshTokenCookieFactory refreshTokenCookieFactory;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(final @Valid @RequestBody LoginRequestDTO request) throws InvalidCredentialsException {
        AuthResult login = authService.login(request.email(), request.password());

        ResponseCookie cookie =
                refreshTokenCookieFactory.create(login.refreshToken());

        return ResponseEntity.ok()
                .header(SET_COOKIE, cookie.toString())
                .body(new AuthResponseDTO(login.accessToken(), login.refreshToken(), userApiMapper.toResponse(login.user())));
    }


    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(final @Valid @RequestBody RegisterLocalRequestDTO request) {
        final User user = authService.register(request.username(), request.email(), request.password(), request.confirmPassword());
        final UserResponseDTO response = userApiMapper.toResponse(user);
        return ResponseEntity
                .status(CREATED)
                .body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(final Authentication authentication) {
        if (authentication == null
                || !(authentication.getPrincipal() instanceof Long userId)) {
            return ResponseEntity.status(UNAUTHORIZED).build();
        }

        final User user = authService.getUser(userId);

        return ResponseEntity.ok(userApiMapper.toResponse(user));
    }


    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            ) String refreshToken
    ) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }

        ResponseCookie cookie = refreshTokenCookieFactory.clear();

        return ResponseEntity.noContent()
                .header(SET_COOKIE, cookie.toString())
                .build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            ) String refreshToken
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }

        AuthResult result =
                authService.refresh(refreshToken);

        ResponseCookie cookie =
                refreshTokenCookieFactory.create(result.refreshToken());

        return ResponseEntity.ok()
                .header(SET_COOKIE, cookie.toString())
                .body(new AuthResponseDTO(result.accessToken(), result.refreshToken(), userApiMapper.toResponse(result.user())));
    }
}
