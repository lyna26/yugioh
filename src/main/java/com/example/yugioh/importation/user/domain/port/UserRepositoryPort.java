package com.example.yugioh.importation.user.domain.port;


import com.example.yugioh.importation.user.domain.model.User;

import java.util.Optional;

public interface UserRepositoryPort {

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    User save(User user);
}
