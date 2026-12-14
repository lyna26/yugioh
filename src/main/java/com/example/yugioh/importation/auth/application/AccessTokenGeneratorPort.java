package com.example.yugioh.importation.auth.application;

import com.example.yugioh.importation.user.domain.model.User;

public interface AccessTokenGeneratorPort {
    String generate(User user);
}
