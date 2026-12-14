package com.example.yugioh.importation.infrastructure.out;


import com.fasterxml.jackson.annotation.JsonProperty;

public record YgoCardImageDto(
        Long id,

        @JsonProperty("image_url")
        String imageUrl,

        @JsonProperty("image_url_small")
        String smallImageUrl,

        @JsonProperty("image_url_cropped")
        String croppedImageUrl
) {
}