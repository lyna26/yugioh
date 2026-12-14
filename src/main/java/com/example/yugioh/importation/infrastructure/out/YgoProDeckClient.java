package com.example.yugioh.importation.infrastructure.out;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
public class YgoProDeckClient {
    private static final Duration API_TIMEOUT = Duration.ofSeconds(30);
    private static final String NO_CARD_MATCHING = "No card matching your query";

    private final WebClient webClient;

    public YgoProDeckClient(
            @Qualifier("ygoProDeckWebClient") WebClient webClient
    ) {
        this.webClient = webClient;
    }

    public List<YgoCardDto> fetchPage(int offset, int limit) {

        if (offset < 0) {
            throw new IllegalArgumentException("Offset cannot be negative");
        }

        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }

        log.info(
                "Fetching YGOPRODeck cards: offset={}, limit={}",
                offset,
                limit
        );

        YgoApiResponse response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/cardinfo.php")
                        .queryParam("misc", "yes")
                        .queryParam("num", limit)
                        .queryParam("offset", offset)
                        .build())
                .exchangeToMono(clientResponse -> {
                    if (clientResponse.statusCode().is2xxSuccessful()) {
                        return clientResponse.bodyToMono(YgoApiResponse.class)
                                .flatMap(this::toCards);
                    }

                    return clientResponse.bodyToMono(String.class)
                            .defaultIfEmpty("")
                            .flatMap(body -> handleError(
                                    clientResponse.statusCode(),
                                    body,
                                    offset
                            ));
                })
                .timeout(API_TIMEOUT)
                .block();

        if (response == null || response.data() == null) {
            throw new IllegalStateException(
                    "Invalid response received from YGOPRODeck API"
            );
        }

        log.info(
                "{} cards received from YGOPRODeck",
                response.data().size()
        );


        return response.data();
    }

    private Mono<YgoApiResponse> toCards(YgoApiResponse response) {
        if (response == null || response.data() == null) {
            return Mono.error(new IllegalStateException(
                    "Invalid response received from YGOPRODeck API"
            ));
        }

        return Mono.just(response);
    }

    private Mono<YgoApiResponse> handleError(
            HttpStatusCode status,
            String body,
            int offset
    ) {
        if (status.value() == 400 && body.contains(NO_CARD_MATCHING)) {
            log.info(
                    "No more cards to fetch from YGOPRODeck (offset={})",
                    offset
            );

            return Mono.just(new YgoApiResponse(List.of()));
        }

        log.error(
                "YGOPRODeck API error: status={}, body={}",
                status,
                body
        );

        return Mono.error(
                new IllegalStateException(
                        "YGOPRODeck API returned HTTP " + status
                )
        );
    }
}