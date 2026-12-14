package com.example.yugioh.importation.infrastructure.in.batch.writer;

import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.application.card.port.out.CardRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardWriter implements ItemWriter<List<Card>> {

    private final CardRepositoryPort cardRepositoryPort;

    @Override
    public void write(Chunk<? extends List<Card>> chunk) {

        List<Card> cards = chunk.getItems()
                .stream()
                .filter(list -> list != null && !list.isEmpty())
                .flatMap(List::stream)
                .toList();

        if (cards.isEmpty()) {
            log.info("No cards to save.");
            return;
        }

        cardRepositoryPort.upsertAll(cards);

        log.info("{} cards successfully processed for persistence.", cards.size());
    }
}