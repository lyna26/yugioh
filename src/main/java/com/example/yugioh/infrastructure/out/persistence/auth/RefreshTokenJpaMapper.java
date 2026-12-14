package com.example.yugioh.infrastructure.out.persistence.auth;


import com.example.yugioh.infrastructure.out.persistence.auth.RefreshTokenEntity;
import com.example.yugioh.domain.auth.model.RefreshToken;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenJpaMapper {

    public RefreshTokenEntity toEntity(RefreshToken refreshToken) {
        return new RefreshTokenEntity(
                refreshToken.userId(),
                refreshToken.tokenHash(),
                refreshToken.expiresAt(),
                refreshToken.revokedAt()
        );
    }

    public RefreshToken toDomain(RefreshTokenEntity entity) {
        return new RefreshToken(
                entity.getId(),
                entity.getUserId(),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                entity.getRevokedAt()
        );
    }
}