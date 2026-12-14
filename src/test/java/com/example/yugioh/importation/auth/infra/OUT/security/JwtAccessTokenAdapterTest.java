package com.example.yugioh.importation.auth.infra.OUT.security;

import com.example.yugioh.importation.JwtProperties;
import com.example.yugioh.importation.user.domain.model.User;
import com.example.yugioh.importation.user.domain.model.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;
import java.util.Date;

import static com.example.yugioh.importation.auth.domain.model.AuthProvider.LOCAL;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class JwtAccessTokenAdapterTest {

    private static final String SECRET =
            "bXlfc2VjdXJlX3Rlc3Rfa2V5XzMyX2J5dGVzX2xvbmc=";

    private SecretKey secretKey;

    private JwtProperties properties;

    private JwtAccessTokenAdapter adapter;

    @BeforeEach
    void setUp() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);

        secretKey = Keys.hmacShaKeyFor(keyBytes);

        properties = new JwtProperties(
                "yugioh-deck-builder",
                900_000, 900_000
        );

        adapter = new JwtAccessTokenAdapter(
                properties,
                secretKey
        );
    }

    @Test
    void shouldGenerateValidJwt() {

        // Given
        User user = User.builder()
                .id(1L)
                .username("userName")
                .email("player@gmail.com")
                .password("dsfdzf")
                .role(UserRole.PLAYER)
                .provider(LOCAL)
                .build();

        // When
        String token = adapter.generate(user);

        // Then
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer("yugioh-deck-builder")
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertThat(claims.getSubject()).isEqualTo("1");
        assertThat(claims.getIssuer())
                .isEqualTo("yugioh-deck-builder");
        assertThat(claims.getExpiration()).isAfter(new Date());
        assertThat(claims.getId()).isNotBlank();
    }
}