package com.example.sprint1.model;

public class ChartFactory {

    public static ChartStrategy getStrategy(String type) {

        if (type.equals("BAR")) {
            return new BarChartStrategy();
        } else if (type.equals("PIE")) {
            return new PieChartStrategy();
        }

        throw new IllegalArgumentException("Unknown chart type");
    }
}