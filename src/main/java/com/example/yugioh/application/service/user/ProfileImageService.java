package com.example.yugioh.application.service.user;

import com.example.yugioh.application.port.in.user.ProfileImageUseCase;
import com.example.yugioh.application.port.out.user.ProfileImageStoragePort;
import com.example.yugioh.application.port.out.user.UserRepositoryPort;
import com.example.yugioh.domain.user.model.ProfileImageType;
import com.example.yugioh.domain.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProfileImageService implements ProfileImageUseCase {
    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/gif",
            "image/webp"
    );

    private final UserRepositoryPort userRepository;
    private final ProfileImageStoragePort profileImageStorage;

    @Override
    public User updateProfileImage(
            Long userId,
            ProfileImageType type,
            byte[] content,
            String contentType
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is required");
        }

        if (type == null) {
            throw new IllegalArgumentException("Profile image type is required");
        }

        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("Image file is required");
        }

        if (content.length > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("Image must be 5 MB or smaller");
        }

        String normalizedContentType = normalizeContentType(contentType);

        if (!ALLOWED_CONTENT_TYPES.contains(normalizedContentType)) {
            throw new IllegalArgumentException("Unsupported image format (PNG, JPEG, GIF or WebP only)");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        String previousImageUrl = user.profileImageUrl(type);
        String newImageUrl = profileImageStorage.store(userId, type, content, normalizedContentType);

        try {
            User savedUser = userRepository.save(user.withProfileImage(type, newImageUrl));

            if (previousImageUrl != null && !previousImageUrl.isBlank()
                    && !previousImageUrl.equals(newImageUrl)) {
                profileImageStorage.delete(previousImageUrl);
            }

            return savedUser;
        } catch (RuntimeException exception) {
            profileImageStorage.delete(newImageUrl);
            throw exception;
        }
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return "";
        }

        return contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
    }
}
