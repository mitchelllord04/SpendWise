package com.example.sprint1.model;
public class Dashboard {
    // Instance variables
    private String dashboardId;
    private String charts;
    private String spendingSummary;

    // Constructor
    public Dashboard(String dashboardId, String charts, String spendingSummary) {
        this.dashboardId = dashboardId;
        this.charts = charts;
        this.spendingSummary = spendingSummary;
    }

    // Getter and Setter for dashboardId
    public String getDashboardId() {
        return dashboardId;
    }

    public void setDashboardId(String dashboardId) {
        this.dashboardId = dashboardId;
    }

    // Getter and Setter for charts
    public String getCharts() {
        return charts;
    }

    public void setCharts(String charts) {
        this.charts = charts;
    }

    // Getter and Setter for spendingSummary
    public String getSpendingSummary() {
        return spendingSummary;
    }

    public void setSpendingSummary(String spendingSummary) {
        this.spendingSummary = spendingSummary;
    }
}