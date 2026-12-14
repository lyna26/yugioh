package com.example.yugioh.importation.infrastructure.in.batch.reader;

import com.example.yugioh.importation.infrastructure.out.YgoCardDto;
import com.example.yugioh.importation.infrastructure.out.YgoProDeckClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemStreamReader;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@Slf4j
@StepScope
public class CardReader implements ItemStreamReader<YgoCardDto> {
    private static final String OFFSET_KEY = "cards.reader.offset";
    private static final String INDEX_KEY = "cards.reader.index";

    private static final int PAGE_SIZE = 100;

    private final YgoProDeckClient ygoProDeckClient;

    private List<YgoCardDto> currentPage = List.of();

    private int offset;
    private int index;

    private boolean finished;

    public CardReader(YgoProDeckClient ygoProDeckClient) {
        this.ygoProDeckClient = ygoProDeckClient;
    }

    @Override
    public void open(ExecutionContext executionContext) {
        offset = executionContext.getInt(OFFSET_KEY, 0);
        index = executionContext.getInt(INDEX_KEY, 0);

        currentPage = List.of();
        finished = false;

        log.info(
                "Opening CardApiReader: offset={}, index={}",
                offset,
                index
        );
    }

    @Override
    public YgoCardDto read() {

        if (finished) {
            return null;
        }

        if (currentPage.isEmpty() || index >= currentPage.size()) {

            if (!currentPage.isEmpty()) {
                offset += currentPage.size();
                index = 0;
            }

            currentPage = ygoProDeckClient.fetchPage(
                    offset,
                    PAGE_SIZE
            );

            if (currentPage.isEmpty()) {
                finished = true;

                log.info("No more cards to import.");

                return null;
            }

            log.info(
                    "New page loaded: offset={}, size={}",
                    offset,
                    currentPage.size()
            );
        }

        return currentPage.get(index++);
    }

    @Override
    public void update(ExecutionContext executionContext) {
        executionContext.putInt(OFFSET_KEY, offset);
        executionContext.putInt(INDEX_KEY, index);
    }

    @Override
    public void close() {
        currentPage = List.of();
        log.info("CardApiReader closed.");
    }
}