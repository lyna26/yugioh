package com.example.yugioh.importation.infrastructure.out;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record YgoMiscInfoDto(
        @JsonProperty("has_effect")
        Boolean hasEffect
) { }