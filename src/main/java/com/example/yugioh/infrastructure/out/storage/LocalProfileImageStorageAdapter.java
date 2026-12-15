package com.example.yugioh.infrastructure.out.storage;

import com.example.yugioh.application.port.out.user.ProfileImageStoragePort;
import com.example.yugioh.domain.user.model.ProfileImageType;
import com.example.yugioh.infrastructure.config.ProfileImageStorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class LocalProfileImageStorageAdapter implements ProfileImageStoragePort {
    public static final String URL_PREFIX = "/uploads/profile-images/";

    private final ProfileImageStorageProperties properties;

    @Override
    public String store(Long userId, ProfileImageType type, byte[] content, String contentType) {
        String extension = extensionFor(contentType);
        String filename = userId + "-" + type.key() + "-" + UUID.randomUUID() + "." + extension;
        Path directory = storageDirectory();

        try {
            Files.createDirectories(directory);
            Path target = directory.resolve(filename).normalize();

            if (!target.startsWith(directory)) {
                throw new IllegalArgumentException("Invalid image path");
            }

            Files.write(target, content, StandardOpenOption.CREATE_NEW);
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to store profile image", exception);
        }

        return URL_PREFIX + filename;
    }

    @Override
    public void delete(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith(URL_PREFIX)) {
            return;
        }

        String filename = imageUrl.substring(URL_PREFIX.length());

        if (filename.isBlank()
                || filename.contains("/")
                || filename.contains("\\")
                || filename.contains("..")) {
            return;
        }

        Path directory = storageDirectory();
        Path target = directory.resolve(filename).normalize();

        if (!target.startsWith(directory)) {
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException exception) {
            log.warn("Unable to delete profile image {}", filename, exception);
        }
    }

    private Path storageDirectory() {
        return Paths.get(properties.profileImagesDir()).toAbsolutePath().normalize();
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/png" -> "png";
            case "image/jpeg" -> "jpg";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            default -> throw new IllegalArgumentException("Unsupported image format");
        };
    }
}
