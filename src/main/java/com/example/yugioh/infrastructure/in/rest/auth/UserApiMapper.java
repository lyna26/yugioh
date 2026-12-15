package com.example.yugioh.infrastructure.in.rest.auth;

import com.example.yugioh.infrastructure.in.rest.auth.dto.response.UserResponseDTO;
import com.example.yugioh.domain.user.model.User;
import org.springframework.stereotype.Component;


@Component
public class UserApiMapper {

    public UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.id(),
                user.username(),
                user.email(),
                user.role(),
                user.avatarUrl(),
                user.playmateUrl(),
                user.sleevesUrl()
        );
    }
}