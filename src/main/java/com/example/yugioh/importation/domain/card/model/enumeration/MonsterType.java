package com.example.yugioh.importation.domain.card.model.enumeration;

public enum MonsterType {
    NORMAL,
    EFFECT,
    RITUAL,
    FUSION,
    SYNCHRO,
    XYZ,
    PENDULUM,
    LINK,
    TOKEN;

    public boolean isToken() {
        return this == TOKEN;
    }
}
