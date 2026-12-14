package com.example.yugioh.infrastructure.in.batch;

import com.example.yugioh.application.port.in.importation.CardsImportUseCase;
import com.example.yugioh.domain.importation.CardsImportLaunchException;
import com.example.yugioh.domain.importation.ImportTrigger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardsImportJobLauncherService implements CardsImportUseCase {
    private final JobLauncher jobLauncher;
    private final Job importCardsJob;

    @Override
    public Long importCards(ImportTrigger mode)  {
        try {
            log.info("Starting card export job...");

            JobParameters params = new JobParametersBuilder()
                    .addLong("requestedAt", System.currentTimeMillis())
                    .addString("mode", mode.toString())
                    .toJobParameters();
            return jobLauncher.run(importCardsJob, params).getId();
        } catch (Exception e) {
            throw new CardsImportLaunchException("Failed to start export job");
        }
    }
}
