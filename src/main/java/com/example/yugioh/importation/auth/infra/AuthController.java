package com.example.yugioh.importation.auth.infra;

import com.example.yugioh.importation.auth.application.AuthService;
import com.example.yugioh.importation.auth.application.InvalidRefreshTokenException;
import com.example.yugioh.importation.auth.domain.InvalidCredentialsException;
import com.example.yugioh.importation.infrastructure.UserApiMapper;
import com.example.yugioh.importation.infrastructure.in.rest.RefreshTokenCookieFactory;
import com.example.yugioh.importation.infrastructure.in.rest.dto.request.LoginRequestDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.request.RegisterLocalRequestDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.AuthResponseDTO;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.UserResponseDTO;
import com.example.yugioh.importation.user.domain.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpHeaders.SET_COOKIE;
import static org.springframework.http.HttpStatus.CREATED;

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
