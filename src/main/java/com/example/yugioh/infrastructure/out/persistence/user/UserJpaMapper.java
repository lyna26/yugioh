package com.example.yugioh.infrastructure.out.persistence.user;


import com.example.yugioh.domain.user.model.User;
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
                entity.getProvider(),
                entity.getAvatarUrl(),
                entity.getPlaymateUrl(),
                entity.getSleevesUrl()
        );
    }
}