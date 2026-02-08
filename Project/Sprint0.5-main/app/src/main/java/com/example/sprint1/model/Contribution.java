package com.example.sprint1.model;

public class Contribution {
    private String userEmail;
    private double amount;
    private long dateMillis;

    public Contribution() {

    }

    public Contribution(String userEmail, double amount, long dateMillis) {
        this.userEmail = userEmail;
        this.amount = amount;
        this.dateMillis = dateMillis;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public long getDateMillis() {
        return dateMillis;
    }

    public void setDateMillis(long dateMillis) {
        this.dateMillis = dateMillis;
    }
}
