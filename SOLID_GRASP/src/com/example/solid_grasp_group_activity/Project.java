package com.example.solid_grasp_group_activity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class Project implements IProject {
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Task> tasks;
    private TeamLeader leader;
    private List<TeamMember> teamMembers;
    private static final Logger LOGGER = Logger.getLogger(Project.class.getName());

    public Project(String name,
                   String description,
                   LocalDate startDate,
                   LocalDate endDate,
                   TeamLeader leader) {
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.leader = leader;
        this.tasks = new ArrayList<>();
        this.teamMembers = new ArrayList<>();
    }

    @Override
    public void addTask(Task task) {
        if (task == null) {
            LOGGER.warning("Cannot add null task");
        }

        if (!tasks.contains(task)) {
            tasks.add(task);
        } else {
            LOGGER.warning("That task already exists!");
        }
    }

    @Override
    public boolean removeTask(Task task) {
        return tasks.remove(task);
    }

    @Override
    public void addTeamMember(TeamMember member) {
        if (!teamMembers.contains(member)) {
            teamMembers.add(member);
        }
    }

    @Override
    public boolean removeTeamMember(TeamMember member) {
        return teamMembers.remove(member);
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public TeamLeader getLeader() {
        return leader;
    }

    public void setLeader(TeamLeader leader) {
        this.leader = leader;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public List<TeamMember> getTeamMembers() {
        return teamMembers;
    }
}
