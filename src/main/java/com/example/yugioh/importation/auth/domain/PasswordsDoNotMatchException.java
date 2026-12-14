package com.example.yugioh.importation.auth.domain;

public class PasswordsDoNotMatchException extends RuntimeException {
    public PasswordsDoNotMatchException(String passwordsAreDifferent) {
    }
}
