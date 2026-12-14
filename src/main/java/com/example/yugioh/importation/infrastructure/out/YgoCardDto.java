package com.example.yugioh.importation.infrastructure.out;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record YgoCardDto(
        Long id,
        String name,
        String type,
        String frameType,
        String desc,
        Integer atk,
        Integer def,
        Integer level,
        String race,
        String attribute,
        Integer scale,
        List<String> typeline,

        @JsonProperty("linkval")
        Integer linkVal,

        @JsonProperty("linkmarkers")
        List<String> linkMarkers,

        @JsonProperty("card_images")
        List<YgoCardImageDto> images,

        @JsonProperty("banlist_info")
        YgoBanlistInfoDto banlistInfo,

        @JsonProperty("misc_info")
        List<YgoMiscInfoDto> miscInfo
) {}
