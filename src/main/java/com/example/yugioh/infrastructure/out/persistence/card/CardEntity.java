package com.example.yugioh.infrastructure.out.persistence.card;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.util.List;


@Entity(name = "CARD")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardEntity {
    @Id
    long id;
    String name;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    String description;
    String imageUrl;
    String imageUrlSmall;
    String race;
    String banlistInfo;
    String frameType;
    Integer level;
    String type;
    @Convert(converter = StringListConverter.class)
    @Column(length = 255)
    List<String> typeline;

    //LINK
    Integer linkVal;
    String linkMarkers;

    //MONSTER
    Integer atk;
    Integer def;
    String attribute;

    //SCALE
    Integer scale;
}
