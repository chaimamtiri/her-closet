package com.hercloset.model;

public enum Color {

    WHITE("#FFFFFF"),
    BLACK("#000000"),
    BEIGE("#F5F5DC"),
    BROWN("#795548"),
    OLIVE("#808000"),
    KHAKI("#C3B091"),
    PINK("#E8B4B8"),
    RED("#FF0000"),
    BURGUNDY("#800020"),
    BLUE("#0000FF"),
    NAVY("#000080"),
    GREEN("#008000"),
    YELLOW("#FFFF00"),
    ORANGE("#FFA500"),
    PURPLE("#800080"),
    GREY("#808080"),
    CREAM("#FFFDD0"),
    IVORY("#FFFFF0"),
    CAMEL("#C19A6B"),
    GOLD("#FFD700"),
    SILVER("#C0C0C0");

    private final String hexCode;

    Color(String hexCode) {
        this.hexCode = hexCode;
    }

    public String getHexCode() {
        return hexCode;
    }
}