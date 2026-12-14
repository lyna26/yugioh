package com.example.yugioh.infrastructure.in.batch.processor;


import com.example.yugioh.infrastructure.out.ygopro.CardApiMapper;
import com.example.yugioh.domain.card.model.Card;
import com.example.yugioh.infrastructure.out.ygopro.YgoCardDto;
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
