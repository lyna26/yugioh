package com.example.yugioh.domain.card.model;


import lombok.Builder;

@Builder
public record CardImage (
    String sourceUrl,
    String smallImageUrl
    ){
}