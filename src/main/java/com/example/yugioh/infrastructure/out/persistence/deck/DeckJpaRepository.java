package com.example.yugioh.infrastructure.out.persistence.deck;

import com.example.yugioh.infrastructure.out.persistence.deck.DeckEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface
DeckJpaRepository extends JpaRepository<DeckEntity, Long> {
    List<DeckEntity> findAllByUserId(Long playerId);
    Optional<DeckEntity> findByIdAndUserId(Long deckId, Long playerId);
    boolean existsByNameAndUserId(String name, Long playerId);
    void deleteByIdAndUserId(Long deckId, Long playerId);

    @Modifying( flushAutomatically = true, clearAutomatically = true)
    @Query("""
    UPDATE DeckEntity d
    SET d.name = :newName
    WHERE d.id = :deckId
      AND d.user.id = :playerId
    """)
    int rename(
            @Param("deckId") Long deckId,
            @Param("newName") String newName,
            @Param("playerId") Long playerId
    );
}
