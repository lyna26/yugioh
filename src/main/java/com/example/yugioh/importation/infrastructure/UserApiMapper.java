package com.example.yugioh.importation.infrastructure;

import com.example.yugioh.importation.infrastructure.in.rest.dto.response.UserResponseDTO;
import com.example.yugioh.importation.user.domain.model.User;
import org.springframework.stereotype.Component;


@Component
public class UserApiMapper {

    public UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.id(),
                user.username(),
                user.email(),
                user.role()
        );
    }
}