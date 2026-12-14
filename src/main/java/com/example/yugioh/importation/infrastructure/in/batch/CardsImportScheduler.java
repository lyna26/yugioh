package com.example.yugioh.importation.infrastructure.in.batch;


import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import static com.example.yugioh.importation.domain.importation.ImportTrigger.SCHEDULED;

@Component
@RequiredArgsConstructor
public class CardsImportScheduler {
    private final CardsImportJobLauncherService cardsImportJobLauncherService;

    @Scheduled(cron = "${yugioh.import.cron}")
    public void importCards() {
        cardsImportJobLauncherService.importCards(SCHEDULED);
    }
}