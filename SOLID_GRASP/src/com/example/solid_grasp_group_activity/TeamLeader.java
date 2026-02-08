package com.example.solid_grasp_group_activity;

import java.util.List;
import java.util.logging.Logger;

public class TeamLeader extends TeamMember{
    private List<Project> projects;

    private static final Logger LOGGER = Logger.getLogger(TeamLeader.class.getName());

    public TeamLeader(String name, String email, List<Project> projects) {
        super(name, email);
        this.projects = projects;
    }

    public void acceptMember(TeamMember member, Project project) {
        if (project.getLeader() != this) {
            LOGGER.warning("You are not the leader of this project!");
        } else {
            project.addTeamMember(member);
        }
    }

    public void kickOutMember(TeamMember member, Project project) {
        if (member instanceof TeamLeader) {
            LOGGER.warning("You cannot kick out another team leader!");
        } else if (project.getLeader() != this){
            LOGGER.warning("You are not the leader of this project!");
        } else {
            project.removeTeamMember(member);
        }
    }

    public List<Project> getProjects() {
        return projects;
    }
}
