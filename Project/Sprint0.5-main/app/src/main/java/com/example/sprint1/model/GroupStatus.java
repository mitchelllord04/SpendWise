package com.example.sprint1.model;

public enum GroupStatus {
    IN_PROGRESS("In-progress"),
    INCOMPLETE("Incomplete"),
    COMPLETED("Completed");

    private final String displayName;

    GroupStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}