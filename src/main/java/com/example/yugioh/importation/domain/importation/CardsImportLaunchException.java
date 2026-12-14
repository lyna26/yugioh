package com.example.yugioh.importation.domain.importation;

public class CardsImportLaunchException extends RuntimeException {
    public CardsImportLaunchException(String failedToStartExportJob) {
        super(failedToStartExportJob);
    }
}
