package com.example.yugioh.importation.application.deck;


import com.example.yugioh.importation.domain.deck.DeckRule;
import com.example.yugioh.importation.domain.deck.model.DeckContentRule;
import com.example.yugioh.importation.domain.deck.model.DeckMaxCopyRule;
import com.example.yugioh.importation.domain.deck.model.DeckSizeRule;
import com.example.yugioh.importation.domain.deck.model.DeckValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DeckValidatorConfiguration {

    @Bean
    public DeckRule deckSizeRule() {
        return new DeckSizeRule();
    }

    @Bean
    public DeckRule deckContentRule() {
        return new DeckContentRule();
    }

    @Bean
    public DeckRule deckMaxCopyRule() {
        return new DeckMaxCopyRule();
    }

    @Bean
    public DeckValidator deckValidator(List<DeckRule> rules) {
        return new DeckValidator(rules);
    }
}