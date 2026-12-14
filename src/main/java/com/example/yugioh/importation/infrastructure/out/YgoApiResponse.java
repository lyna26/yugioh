package com.example.yugioh.importation.infrastructure.out;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
public record YgoApiResponse(
        List<YgoCardDto> data
) {
}