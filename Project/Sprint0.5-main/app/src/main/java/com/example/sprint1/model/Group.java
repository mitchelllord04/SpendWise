package com.example.sprint1.model;

import java.util.ArrayList;
import java.util.List;

public class Group {
    private String id;
    private String name;
    private String creatorEmail;
    private String challengeTitle;
    private GroupStatus status;
    private double goalAmount;
    private Frequency frequency;
    private String notes;
    private long dateCreated;
    private List<Contribution> contributions;

    // Empty constructor
    public Group() {

    }

    public Group(String id, String name, String creatorEmail, String challengeTitle,
                 double goalAmount, Frequency frequency, String notes) {
        this.id = id;
        this.name = name;
        this.creatorEmail = creatorEmail;
        this.challengeTitle = challengeTitle;
        this.goalAmount = goalAmount;
        this.frequency = frequency;
        this.notes = notes;
        this.status = GroupStatus.IN_PROGRESS;
        this.contributions = new ArrayList<>();
    }

    // Getters & setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCreatorEmail() {
        return creatorEmail;
    }

    public void setCreatorEmail(String creatorEmail) {
        this.creatorEmail = creatorEmail;
    }

    public String getChallengeTitle() {
        return challengeTitle;
    }

    public void setChallengeTitle(String challengeTitle) {
        this.challengeTitle = challengeTitle;
    }

    public double getGoalAmount() {
        return goalAmount;
    }

    public void setGoalAmount(double goalAmount) {
        this.goalAmount = goalAmount;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public long getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(long dateCreated) {
        this.dateCreated = dateCreated;
    }

    public List<Contribution> getContributions() {
        return contributions;
    }

    public void setContributions(List<Contribution> contributions) {
        this.contributions = contributions;
    }

    public GroupStatus getStatus() {
        return status;
    }

    public void setStatus(GroupStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return name;
    }
}
