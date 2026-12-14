package com.example.yugioh.infrastructure.out.ygopro;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
public record YgoApiResponse(
        List<YgoCardDto> data
) {
}