package com.example.yugioh.importation.infrastructure.in.rest.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Forwards the client-side routes to the React entry point so that refreshing
 * or opening a deep link works when the frontend is served by Spring Boot.
 */
@Controller
public class SpaController {

    @GetMapping({
            "/",
            "/login",
            "/register",
            "/decks",
            "/home",
            "/profile",
            "/profile/**",
            "/deckbuilder/**"
    })
    public String index() {
        return "forward:/index.html";
    }
}
