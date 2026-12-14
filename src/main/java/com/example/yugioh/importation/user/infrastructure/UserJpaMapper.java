package com.example.yugioh.importation.user.infrastructure;


import com.example.yugioh.importation.user.domain.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserJpaMapper {
    public User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getPassword(),
                entity.getRole(),
                entity.getProvider()
        );
    }
}