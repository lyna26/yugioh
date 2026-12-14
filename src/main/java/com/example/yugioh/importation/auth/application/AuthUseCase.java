package com.example.yugioh.importation.auth.application;


import com.example.yugioh.importation.auth.domain.InvalidCredentialsException;
import com.example.yugioh.importation.auth.infra.AuthResult;
import com.example.yugioh.importation.user.domain.model.User;


public interface AuthUseCase {
    AuthResult login(String email, String password) throws InvalidCredentialsException;
    AuthResult refresh(String rawRefreshToken);
    User register(String username, String email, String password, String confirmationPassword);
    void logout(String refreshToken);
}
