package com.example.yugioh.importation.application.card;

import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.domain.card.model.CardImage;
import com.example.yugioh.importation.domain.card.model.enumeration.LinkMarker;
import com.example.yugioh.importation.infrastructure.out.YgoBanlistInfoDto;
import com.example.yugioh.importation.infrastructure.out.YgoCardDto;
import com.example.yugioh.importation.infrastructure.out.YgoCardImageDto;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.example.yugioh.importation.domain.card.model.enumeration.Limit.NO_LIMITED;


@Component
public class CardApiMapper {
    public List<Card> fromYgoCardDto(YgoCardDto ygoCardDto) {
        if (ygoCardDto == null || ygoCardDto.images() == null) {
            return Collections.emptyList();
        }
        return ygoCardDto.images().stream().map(image -> toCard(ygoCardDto, image)).toList();
    }


    public Card toCard(YgoCardDto dto, YgoCardImageDto image) {
        if (dto == null && image == null) {
            return null;
        }

        Card card = Card.builder()
                .id(image.id())
                .cardImage(CardImage.builder().
                                smallImageUrl(image.smallImageUrl())
                                .sourceUrl(image.imageUrl())
                        .build()
                )
                .typeline(dto.typeline())
                .name(dto.name())
                .type(dto.type())
                .description(dto.desc())
                .atk(dto.atk())
                .def(dto.def())
                .level(dto.level())
                .scale(dto.scale())
                .linkVal(dto.linkVal())
                .race(dto.race())
                .attribute(dto.attribute())
                .frameType(dto.frameType())
                .linkMarkers(linkMarkersAsString(dto.linkMarkers()))
                .banlistInfo(getBanList(dto.banlistInfo()))
                .build();
        return card;
    }


    String linkMarkersAsString(List<String> markers) {
        if (markers == null || markers.isEmpty()) {
            return "";
        }
        return markers.stream()
                .filter(m -> m != null)
                .map(LinkMarker::getArrowForMarker)
                .collect(Collectors.joining(", "));
    }

    String getBanList(YgoBanlistInfoDto banList) {
        if (banList == null || banList.banTcg() == null) {
            return NO_LIMITED.getLimitName();
        }
        return banList.banTcg().replace('-', '_').toUpperCase();
    }
}