package com.example.solid_grasp_group_activity;

import java.time.LocalDate;
import java.util.logging.Logger;

public class UrgentTask extends Task {
    private static final Logger LOGGER = Logger.getLogger(UrgentTask.class.getName());

    public UrgentTask(String title,
                      String description,
                      LocalDate dueDate,
                      Status status) {
        super(title, description, dueDate, status, Priority.HIGH);
    }

    public void alertTeam() {
        LOGGER.info("Urgent task created, all team members please review");
    }
}
