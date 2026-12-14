package com.example.yugioh.importation.domain.card.model;


import lombok.Builder;

import java.util.List;

@Builder
public record Card(
    Long id,
    String name,
    String description,
    CardImage cardImage,
    String race,
    String banlistInfo,
    String frameType,
    List<String> typeline,
    Integer level,
    String type,
    //LINK
    Integer linkVal,
    String linkMarkers,

    //MONSTER
    Integer atk,
    Integer def,
    String attribute,

    //SCALE
    Integer scale
){}

