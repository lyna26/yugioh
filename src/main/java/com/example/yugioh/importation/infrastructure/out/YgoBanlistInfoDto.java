package com.example.yugioh.importation.infrastructure.out;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record YgoBanlistInfoDto(
        @JsonProperty("ban_tcg")
        String banTcg
) {}