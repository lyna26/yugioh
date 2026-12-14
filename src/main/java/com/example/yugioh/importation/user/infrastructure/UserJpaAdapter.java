package com.example.yugioh.importation.user.infrastructure;


import com.example.yugioh.importation.domain.deck.model.CardNotFoundInDeckException;
import com.example.yugioh.importation.infrastructure.CardNotFoundEmailException;
import com.example.yugioh.importation.user.domain.model.User;
import com.example.yugioh.importation.user.domain.port.UserRepositoryPort;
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
        UserEntity savedEntity= jpaRepository.findById(id).orElseThrow(() -> new CardNotFoundInDeckException(id));
        return Optional.ofNullable(mapper.toDomain(savedEntity));
    }


    @Override
    public Optional<User> findByEmail(String email) {
        UserEntity byEmail = jpaRepository.findByEmail(email).orElseThrow(() -> new CardNotFoundEmailException(email));
        return Optional.ofNullable(mapper.toDomain(byEmail));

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
        UserEntity entity =

              UserEntity.builder()
                      .username(user.username())
                      .email(user.email())
                      .password(user.password())
                      .role(user.role())
                      .provider(user.provider())
                      .build();

        UserEntity savedEntity = jpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }
}
