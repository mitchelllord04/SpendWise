package com.example.sprint1.model;

import java.util.List;

public interface ChartStrategy {
    void generateChartData(List<BudgetAnalytics> data, Object chart);
}
