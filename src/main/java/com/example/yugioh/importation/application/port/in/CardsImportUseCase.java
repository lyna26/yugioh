package com.example.yugioh.importation.application.port.in;

import com.example.yugioh.importation.domain.importation.ImportTrigger;


public interface CardsImportUseCase {
    Long importCards(
            ImportTrigger mode
    ) ;
}