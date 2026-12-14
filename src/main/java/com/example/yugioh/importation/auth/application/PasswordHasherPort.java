package com.example.yugioh.importation.auth.application;



public interface PasswordHasherPort {

    String hash(String rawPassword);

    boolean matches(
            String rawPassword,
            String passwordHash
    );
}