package com.example.yugioh.domain.importation;

public class CardsImportLaunchException extends RuntimeException {
    public CardsImportLaunchException(String failedToStartExportJob) {
        super(failedToStartExportJob);
    }
}
