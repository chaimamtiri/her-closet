package com.hercloset.model;

public enum Season {

    SPRING("Printemps"),
    SUMMER("Été"),
    AUTUMN("Automne"),
    WINTER("Hiver"),
    ALL_SEASONS("Toutes les saisons");

    private final String label;

    Season(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isSuitableFor(Season season) {
        return this == ALL_SEASONS || this == season;
    }
}