package com.example.solid_grasp_group_activity;

import java.time.LocalDate;
import java.util.Objects;

public abstract class Task {
    private String title;
    private String description;
    private LocalDate dueDate;
    private Status status;
    private Priority priority;

    protected Task(String title,
                String description,
                LocalDate dueDate,
                Status status,
                Priority priority) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
        this.priority = priority;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Task)) {
            return false;
        }

        Task other = (Task) o;

        return title.equals(other.title) && dueDate.equals(other.dueDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, dueDate);
    }
}
