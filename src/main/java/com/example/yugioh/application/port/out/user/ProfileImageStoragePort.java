package com.example.yugioh.application.port.out.user;

import com.example.yugioh.domain.user.model.ProfileImageType;

public interface ProfileImageStoragePort {
    String store(Long userId, ProfileImageType type, byte[] content, String contentType);

    void delete(String imageUrl);
}
