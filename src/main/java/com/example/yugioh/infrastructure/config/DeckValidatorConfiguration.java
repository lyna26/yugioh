package com.example.yugioh.infrastructure.config;


import com.example.yugioh.domain.deck.rule.DeckRule;
import com.example.yugioh.domain.deck.rule.DeckContentRule;
import com.example.yugioh.domain.deck.rule.DeckMaxCopyRule;
import com.example.yugioh.domain.deck.rule.DeckSizeRule;
import com.example.yugioh.domain.deck.validation.DeckValidator;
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