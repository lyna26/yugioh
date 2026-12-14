package com.example.yugioh.importation.user.domain.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String email) {
        super("A user already exists with email: " + email);
    }
}