package com.example.yugioh.infrastructure.out.persistence.card;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardJpaRepository extends JpaRepository<CardEntity, Long> {
    List<CardEntity> findTop60ByNameContainingIgnoreCase(String name);
}
