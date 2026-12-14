package com.example.yugioh.importation.auth.infra.OUT.security;


import com.example.yugioh.importation.auth.application.RefreshTokenEntity;
import com.example.yugioh.importation.auth.domain.model.RefreshToken;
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