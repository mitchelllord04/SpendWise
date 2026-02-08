package com.example.sprint1.model;


import android.graphics.Color;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

public class PieChartStrategy implements ChartStrategy {
    @Override
    public void generateChartData(List<BudgetAnalytics> list, Object chart) {
        PieChart pieChart = (PieChart) chart;

        if (pieChart == null) {
            return;
        }

        if (list == null || list.isEmpty()) {
            pieChart.clear();
            pieChart.setNoDataText("No expenses yet.");
            return;
        }

        double totalSpent = 0;
        for (BudgetAnalytics b : list) {
            totalSpent += b.getSpent();
        }

        List<PieEntry> entries = new ArrayList<>();
        for (BudgetAnalytics b : list) {
            if (b.getSpent() > 0) {
                entries.add(new PieEntry((float) b.getSpent(), b.getName()));
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setSliceSpace(3f);
        dataSet.setValueTextSize(13f);
        dataSet.setValueTextColor(Color.WHITE);

        pieChart.setUsePercentValues(true);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format(Locale.US, "%.1f%%", value);
            }
        });

        PieData data = new PieData(dataSet);
        pieChart.setData(data);

        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawEntryLabels(false);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setHoleRadius(55f);
        pieChart.setTransparentCircleRadius(58f);

        pieChart.getLegend().setEnabled(false);

        pieChart.invalidate();
    }
}
