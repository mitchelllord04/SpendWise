package com.example.solid_grasp_group_activity;

public interface IProject {
    void addTask(Task task);
    boolean removeTask(Task task);

    void addTeamMember(TeamMember member);
    boolean removeTeamMember(TeamMember member);

    String getName();
}
