package com.example.yugioh.infrastructure.in.rest.cookie;

import com.example.yugioh.infrastructure.config.RefreshTokenCookieProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;


class RefreshTokenCookieFactoryTest {

    private RefreshTokenCookieFactory factory;

    @BeforeEach
    void setUp() {
        RefreshTokenCookieProperties properties =
                new RefreshTokenCookieProperties(
                        true,
                        "Strict",
                        Duration.ofDays(7)
                );

        factory = new RefreshTokenCookieFactory(properties);
    }

    @Test
    void shouldCreateSecureHttpOnlyCookie() {

        ResponseCookie cookie =
                factory.create("my-refresh-token");

        assertThat(cookie.getName()).isEqualTo("refreshToken");
        assertThat(cookie.getValue()).isEqualTo("my-refresh-token");
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Strict");
        assertThat(cookie.getPath()).isEqualTo("/api/auth");
        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ofDays(7));
    }

    @Test
    void shouldClearRefreshTokenCookie() {

        ResponseCookie cookie = factory.clear();

        assertThat(cookie.getName()).isEqualTo("refreshToken");
        assertThat(cookie.getValue()).isEmpty();
        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ZERO);
        assertThat(cookie.isHttpOnly()).isTrue();
    }
}