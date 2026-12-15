package com.hercloset.model;

public enum Category {

    TOP("Hauts"),
    BOTTOM("Bas"),
    DRESS("Robes"),
    OUTERWEAR("Vestes et manteaux"),
    SHOES("Chaussures"),
    HIJAB("Hijabs"),
    BAG("Sacs"),
    ACCESSORY("Accessoires"),
    SPORTSWEAR("Vêtements de sport"),
    NIGHTWEAR("Vêtements de nuit");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}