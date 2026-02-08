package com.example.sprint1.model;

import java.util.Calendar;

/**
 * Abstract class representing a generic finance item.
 * Superclass to Expense and Budget classes
 */
public abstract class FinanceItem {
    private String name;
    private Category category;
    private long date;
    private String description;

    protected FinanceItem() {
        // Firestore requires an empty constructor
    }

    protected FinanceItem(String name, Category category, long date, String description) {
        this.name = name;
        this.category = category;
        this.date = date;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    /**
     * Converts stored date from long int to a Calendar object for formatting
     * @return The stored date as a Calendar object
     */
    public Calendar getDateAsCalendar() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(date);
        return cal;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public abstract double getAmount();
}
