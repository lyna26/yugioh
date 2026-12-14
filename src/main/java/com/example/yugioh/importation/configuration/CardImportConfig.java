package com.example.yugioh.importation.configuration;


import com.example.yugioh.importation.domain.card.model.Card;
import com.example.yugioh.importation.infrastructure.in.batch.processor.CardProcessor;
import com.example.yugioh.importation.infrastructure.in.batch.reader.CardReader;
import com.example.yugioh.importation.infrastructure.in.batch.writer.CardWriter;
import com.example.yugioh.importation.infrastructure.out.YgoCardDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class CardImportConfig {
    private final CardReader cardReader;
    private final CardProcessor cardProcessor;
    private final CardWriter cardWriter;


    private final String IMPORT_CARDS = "importCards";

    private final int CHUNK = 1000;

    @Bean
    public Job importCardsJob(JobRepository jobRepository, Step importCardsStep) {
        return new JobBuilder(IMPORT_CARDS, jobRepository)
                .start(importCardsStep)
                .build();
    }

    @Bean
    public Step importCardsStep(JobRepository jobRepository,
                                PlatformTransactionManager transactionManager
    ) {

        return new StepBuilder(IMPORT_CARDS, jobRepository)
                .<YgoCardDto, List<Card>>chunk(CHUNK, transactionManager)
                .reader(cardReader)
                .processor(cardProcessor)
                .writer(cardWriter)
                .build();
    }
}
