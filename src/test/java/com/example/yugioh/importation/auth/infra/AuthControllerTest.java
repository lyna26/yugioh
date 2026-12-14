package com.example.yugioh.importation.auth.infra;

import com.example.yugioh.importation.auth.application.AuthService;
import com.example.yugioh.importation.auth.infra.OUT.security.JwtTokenVerifier;
import com.example.yugioh.importation.infrastructure.UserApiMapper;
import com.example.yugioh.importation.infrastructure.in.rest.RefreshTokenCookieFactory;
import com.example.yugioh.importation.infrastructure.in.rest.RefreshTokenCookieProperties;
import com.example.yugioh.importation.infrastructure.in.rest.dto.request.RegisterLocalRequestDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({UserApiMapper.class, RefreshTokenCookieFactory.class})
@EnableConfigurationProperties(RefreshTokenCookieProperties.class)
@TestPropertySource(properties = {
        "security.refresh-cookie.secure=1",
        "security.refresh-cookie.same-site=Strict",
        "security.refresh-cookie.max-age=7d"
})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtTokenVerifier jwtTokenVerifier;

    @Test
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {

        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "invalid-email",
                "MyPassword123!",
                "MyPassword123!"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestWhenUsernameIsBlank() throws Exception {
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "",
                "player@test.com",
                "MyPassword123!",
                "MyPassword123!"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestWhenPasswordIsTooShort() throws Exception {
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "player@test.com",
                "Abc123!",
                "Abc123!"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestWhenPasswordHasNoLowercaseLetter() throws Exception {
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "player@test.com",
                "MYPASSWORD123!",
                "MYPASSWORD123!"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestWhenPasswordHasNoUppercaseLetter() throws Exception {
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "player@test.com",
                "mypassword123!",
                "mypassword123!"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestWhenPasswordHasNoDigit() throws Exception {
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "player@test.com",
                "MyPasswordTest!",
                "MyPasswordTest!"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestWhenPasswordHasNoSpecialCharacter() throws Exception {
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "player@test.com",
                "MyPassword1234",
                "MyPassword1234"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldReturnBadRequestWhenPasswordContainsSpaces() throws Exception {
        RegisterLocalRequestDTO request = new RegisterLocalRequestDTO(
                "PlayerOne",
                "player@test.com",
                "MyPassword 123!",
                "MyPassword 123!"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }
}