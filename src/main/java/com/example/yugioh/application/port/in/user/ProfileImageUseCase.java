package com.example.yugioh.application.port.in.user;

import com.example.yugioh.domain.user.model.ProfileImageType;
import com.example.yugioh.domain.user.model.User;

public interface ProfileImageUseCase {
    User updateProfileImage(
            Long userId,
            ProfileImageType type,
            byte[] content,
            String contentType
    );
}
