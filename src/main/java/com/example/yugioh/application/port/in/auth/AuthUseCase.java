package com.example.yugioh.application.port.in.auth;


import com.example.yugioh.domain.auth.exception.InvalidCredentialsException;
import com.example.yugioh.application.service.auth.AuthResult;
import com.example.yugioh.domain.user.model.User;


public interface AuthUseCase {
    AuthResult login(String email, String password) throws InvalidCredentialsException;
    AuthResult refresh(String rawRefreshToken);
    User register(String username, String email, String password, String confirmationPassword);
    void logout(String refreshToken);
    User getUser(Long userId);
}
