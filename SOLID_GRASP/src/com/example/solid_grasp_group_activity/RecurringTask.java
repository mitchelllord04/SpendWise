package com.example.solid_grasp_group_activity;

import java.time.LocalDate;
import java.util.Objects;

public class RecurringTask extends Task {
    private Frequency frequency;

    public RecurringTask(String title,
                         String description,
                         LocalDate dueDate,
                         Status status,
                         Priority priority,
                         Frequency frequency) {
        super(title, description, dueDate, status, priority);
        this.frequency = frequency;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof RecurringTask)) {
            return false;
        }

        RecurringTask other = (RecurringTask) o;
        return super.equals(other) && frequency == other.getFrequency();
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), frequency);
    }
}
