package com.example.sprint1.model;

import androidx.annotation.ColorInt;

/**
 * RIP Yash 😢
 */
public enum Status {
    COMPLETED(0xFF2ECC71),     // green
    IN_PROGRESS(0xFFF1C40F),   // yellow
    INCOMPLETE(0xFFE74C3C);    // red

    @ColorInt
    public final int color;

    Status(@ColorInt int color) {
        this.color = color;
    }

    public String displayText() {
        switch (this) {
        case COMPLETED:   return "Completed";
        case IN_PROGRESS: return "In Progress";
        default:          return "Incomplete";
        }
    }
}