package com.example.yugioh.application.port.out.auth;



public interface PasswordHasherPort {

    String hash(String rawPassword);

    boolean matches(
            String rawPassword,
            String passwordHash
    );
}