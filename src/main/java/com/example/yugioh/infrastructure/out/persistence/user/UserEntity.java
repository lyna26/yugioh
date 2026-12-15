package com.example.yugioh.infrastructure.out.persistence.user;

import com.example.yugioh.infrastructure.out.persistence.deck.DeckEntity;
import com.example.yugioh.domain.auth.model.AuthProvider;
import com.example.yugioh.domain.user.model.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.GenerationType.IDENTITY;

@Entity
@Table( name = "[users]",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_users_email",
                        columnNames = "email"
                ),

                @UniqueConstraint(
                        name = "uk_users_username",
                        columnNames = "username"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(nullable = true)
    private String password;

    @Enumerated(STRING)
    @Column(nullable = false)
    private UserRole role;

    @Enumerated(STRING)
    @Column(nullable = false)
    private AuthProvider provider;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "playmate_url", length = 500)
    private String playmateUrl;

    @Column(name = "sleeves_url", length = 500)
    private String sleevesUrl;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(
            cascade = ALL,
            orphanRemoval = true,
            mappedBy = "user"
    )
    private List<DeckEntity> decks = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
