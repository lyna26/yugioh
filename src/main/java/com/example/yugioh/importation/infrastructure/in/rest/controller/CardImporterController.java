package com.example.yugioh.importation.infrastructure.in.rest.controller;

import com.example.yugioh.importation.infrastructure.in.batch.CardsImportJobLauncherService;
import com.example.yugioh.importation.infrastructure.in.rest.dto.response.CardsImportResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.yugioh.importation.domain.importation.ImportTrigger.MANUAL;

@Slf4j
@RestController
@RequestMapping("/api/admin/cards-import")
@RequiredArgsConstructor
public class CardImporterController {
    private final CardsImportJobLauncherService startCardImportUseCase;

    @PostMapping("/export")
    public ResponseEntity<CardsImportResponseDTO> importCards() {
        Long l = startCardImportUseCase.importCards(MANUAL);

        return ResponseEntity.accepted().body(
                new CardsImportResponseDTO(
                        l,
                        "Import launched with success"
                )
        );
    }
}