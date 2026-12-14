package com.example.yugioh.application.service.auth;

import com.example.yugioh.domain.user.model.User;

public record AuthResult(
        User user,
        String accessToken,
        String refreshToken
) {}
