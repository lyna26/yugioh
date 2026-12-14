package com.example.yugioh.application.port.out.auth;

import com.example.yugioh.domain.user.model.User;

public interface AccessTokenGeneratorPort {
    String generate(User user);
}
