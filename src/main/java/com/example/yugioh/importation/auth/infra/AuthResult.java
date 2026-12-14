package com.example.yugioh.importation.auth.infra;

import com.example.yugioh.importation.user.domain.model.User;

public record AuthResult(
        User user,
        String accessToken,
        String refreshToken
) {}
