// com.example.sprint1.model.Reminder.java
package com.example.sprint1.model;

public class Reminder {
    public enum Type { MISSED_EXPENSE_LOG, BUDGET_THRESHOLD }

    private final String id;
    private final Type type;
    private final String title;
    private final String message;
    private final String payload; // optional, e.g., budgetId or extra JSON

    public Reminder(String id, Type type, String title, String message, String payload) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.message = message;
        this.payload = payload;
    }

    public String getId() { return id; }
    public Type getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getPayload() { return payload; }
}

