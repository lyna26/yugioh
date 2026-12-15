package com.example.yugioh.infrastructure.config;

import com.example.yugioh.infrastructure.out.storage.LocalProfileImageStorageAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class ProfileImageWebConfig implements WebMvcConfigurer {
    private final String profileImagesDir;

    public ProfileImageWebConfig(
            @Value("${yugioh.storage.profile-images-dir:uploads/profile-images}")
            String profileImagesDir
    ) {
        this.profileImagesDir = profileImagesDir;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path directory = Paths.get(profileImagesDir)
                .toAbsolutePath()
                .normalize();

        String location = directory.toUri().toString();

        if (!location.endsWith("/")) {
            location += "/";
        }

        registry.addResourceHandler(LocalProfileImageStorageAdapter.URL_PREFIX + "**")
                .addResourceLocations(location);
    }
}
