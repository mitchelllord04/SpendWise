package com.example.solid_grasp_group_activity;

public abstract class TeamMember {
    private String name;
    private String email;

    protected TeamMember(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public void joinProject(Project project) {
        project.addTeamMember(this);
    }

    public void leaveProject(Project project) {
        project.removeTeamMember(this);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
