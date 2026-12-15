package com.example.yugioh.infrastructure.in.rest.profile;

import com.example.yugioh.application.port.in.user.ProfileImageUseCase;
import com.example.yugioh.domain.user.model.ProfileImageType;
import com.example.yugioh.domain.user.model.User;
import com.example.yugioh.infrastructure.in.rest.auth.UserApiMapper;
import com.example.yugioh.infrastructure.in.rest.auth.dto.response.UserResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/profile/images")
public class ProfileImageController {
    private final ProfileImageUseCase profileImageUseCase;
    private final UserApiMapper userApiMapper;

    @PostMapping(value = "/{type}", consumes = MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponseDTO> upload(
            @PathVariable String type,
            @RequestPart("file") MultipartFile file,
            Authentication authentication
    ) throws IOException {
        if (authentication == null
                || !(authentication.getPrincipal() instanceof Long userId)) {
            return ResponseEntity.status(UNAUTHORIZED).build();
        }

        ProfileImageType imageType = ProfileImageType.fromKey(type);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        User user = profileImageUseCase.updateProfileImage(
                userId,
                imageType,
                file.getBytes(),
                file.getContentType()
        );

        return ResponseEntity.ok(userApiMapper.toResponse(user));
    }
}
