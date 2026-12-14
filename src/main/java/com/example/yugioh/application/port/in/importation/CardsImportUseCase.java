package com.example.yugioh.application.port.in.importation;

import com.example.yugioh.domain.importation.ImportTrigger;


public interface CardsImportUseCase {
    Long importCards(
            ImportTrigger mode
    ) ;
}