package com.example.sprint1.model;

import java.util.Calendar;

public class Membership {

    private String id;
    private String groupId;
    private String userEmail;
    private Frequency frequency;
    private double contribution;
    private long startDate;
    private long endDate;
    private MembershipStatus status;

    public Membership() {

    }

    public Membership(String groupId,
                      String userEmail,
                      Frequency groupFrequency,
                      long startDateMillis) {
        this.groupId = groupId;
        this.userEmail = userEmail;
        this.frequency = groupFrequency;
        this.contribution = 0.0;
        this.startDate = startDateMillis;

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(startDateMillis);

        if (groupFrequency == Frequency.WEEKLY) {
            cal.add(Calendar.DAY_OF_YEAR, 7);
        } else {
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        }

        this.endDate = cal.getTimeInMillis();
        this.status = MembershipStatus.ACTIVE;
    }

    public Membership(String groupId, String userEmail, Frequency groupFrequency) {
        this(groupId, userEmail, groupFrequency, System.currentTimeMillis());
    }

    public Membership(Membership other) {
        this.groupId = other.groupId;
        this.userEmail = other.userEmail;
        this.frequency = other.frequency;
        this.contribution = other.contribution;
        this.startDate = other.startDate;
        this.endDate = other.endDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public double getContribution() {
        return contribution;
    }

    public void setContribution(double contribution) {
        this.contribution = contribution;
    }

    public long getStartDate() {
        return startDate;
    }

    public void setStartDate(long startDate) {
        this.startDate = startDate;
    }

    public long getEndDate() {
        return endDate;
    }

    public void setEndDate(long endDate) {
        this.endDate = endDate;
    }

    public MembershipStatus getStatus() {
        return status;
    }

    public void setStatus(MembershipStatus status) {
        this.status = status;
    }
}