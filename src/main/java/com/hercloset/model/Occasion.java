package com.hercloset.model;

/**
 * Represents the different occasions
 * for which an outfit can be created.
 */
public enum Occasion {

    CASUAL("Quotidien"),
    UNIVERSITY("Université"),
    WORK("Travail"),
    INTERVIEW("Entretien professionnel"),
    FORMAL("Événement formel"),
    WEDDING("Mariage"),
    EVENING("Soirée"),
    DINNER("Dîner"),
    TRAVEL("Voyage"),
    SPORT("Sport"),
    SHOPPING("Shopping"),
    BEACH("Plage"),
    HOME("Maison"),
    BRUNCH("Brunch"),
    CEREMONY("Cérémonie");

    private final String label;

    Occasion(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Indicates whether the occasion
     * is related to professional activities.
     */
    public boolean isProfessional() {
        return this == WORK || this == INTERVIEW;
    }

    /**
     * Indicates whether the occasion
     * generally requires formal clothing.
     */
    public boolean isFormal() {
        return switch (this) {
            case FORMAL, WEDDING, CEREMONY, INTERVIEW -> true;
            default -> false;
        };
    }

    /**
     * Indicates whether the occasion
     * is generally associated with casual clothing.
     */
    public boolean isCasual() {
        return switch (this) {
            case CASUAL, UNIVERSITY, SHOPPING,
                 HOME, BRUNCH, TRAVEL -> true;
            default -> false;
        };
    }
}