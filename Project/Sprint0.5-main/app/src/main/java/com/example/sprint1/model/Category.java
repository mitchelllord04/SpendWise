package com.example.sprint1.model;

public enum Category {
    GROCERIES("Groceries"),
    RENT("Rent"),
    UTILITIES("Utilities"),
    TRANSPORTATION("Transportation"),
    ENTERTAINMENT("Entertainment"),
    SAVINGS("Savings"),
    OTHER("Other");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}