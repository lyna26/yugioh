package com.example.yugioh.importation.infrastructure.in.batch.processor;


import com.example.yugioh.importation.application.card.CardApiMapper;
import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.infrastructure.out.YgoCardDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class CardProcessor implements ItemProcessor<YgoCardDto, List<Card>> {
    private final CardApiMapper jsonToCardMapper;

    @Override
    public List<Card> process(YgoCardDto ygoCardDto) {
        return jsonToCardMapper.fromYgoCardDto(ygoCardDto);

    }
}
