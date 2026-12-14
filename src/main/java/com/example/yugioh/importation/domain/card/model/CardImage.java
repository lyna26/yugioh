package com.example.yugioh.importation.domain.card.model;


import lombok.Builder;

@Builder
public record CardImage (
    String sourceUrl,
    String smallImageUrl
    ){
}