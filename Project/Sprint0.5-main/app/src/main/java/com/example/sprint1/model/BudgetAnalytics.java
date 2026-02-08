package com.example.sprint1.model;

/**
 * Makes budget data easier to represent with MPAndroidChart
 */
public class BudgetAnalytics {
    private String name;
    private double spent;
    private double goal;

    public BudgetAnalytics(String name, double spent, double goal) {
        this.name = name;
        this.spent = spent;
        this.goal = goal;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getSpent() {
        return spent;
    }

    public void setSpent(double spent) {
        this.spent = spent;
    }

    public double getGoal() {
        return goal;
    }

    public void setGoal(double goal) {
        this.goal = goal;
    }
}
