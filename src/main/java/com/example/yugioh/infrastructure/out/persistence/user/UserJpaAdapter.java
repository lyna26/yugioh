package com.example.yugioh.infrastructure.out.persistence.user;


import com.example.yugioh.application.port.out.user.UserRepositoryPort;
import com.example.yugioh.domain.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserJpaAdapter implements UserRepositoryPort {
    private final UserJpaRepository jpaRepository;
    private final UserJpaMapper mapper;

    @Override
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }


    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaRepository.existsByUsername(username);
    }

    @Override
    @Transactional
    public User save(User user) {
        UserEntity entity;

        if (user.id() != null) {
            entity = jpaRepository.findById(user.id())
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + user.id()));
        } else {
            entity = new UserEntity();
        }

        entity.setUsername(user.username());
        entity.setEmail(user.email());
        entity.setPassword(user.password());
        entity.setRole(user.role());
        entity.setProvider(user.provider());
        entity.setAvatarUrl(user.avatarUrl());
        entity.setPlaymateUrl(user.playmateUrl());
        entity.setSleevesUrl(user.sleevesUrl());

        UserEntity savedEntity = jpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }
}
