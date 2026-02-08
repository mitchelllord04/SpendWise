package com.example.sprint1.model;

import android.graphics.Color;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class BarChartStrategy implements ChartStrategy {

    @Override
    public void generateChartData(List<BudgetAnalytics> list, Object chart) {

        BarChart barChart = (BarChart) chart;

        if (list == null || list.isEmpty()) {
            barChart.clear();
            barChart.setNoDataText("No budgets yet.");
            return;
        }

        ArrayList<BarEntry> spentEntries = new ArrayList<>();
        ArrayList<BarEntry> goalEntries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            BudgetAnalytics b = list.get(i);

            spentEntries.add(new BarEntry(i, (float) b.getSpent()));
            goalEntries.add(new BarEntry(i, (float) b.getGoal()));
            labels.add(b.getName());
        }

        BarDataSet spentSet = new BarDataSet(spentEntries, "Spent");
        BarDataSet goalSet = new BarDataSet(goalEntries, "Goal");

        spentSet.setColor(Color.RED);
        goalSet.setColor(Color.GREEN);
        spentSet.setDrawValues(false);
        goalSet.setDrawValues(false);

        BarData data = new BarData(spentSet, goalSet);

        float barWidth = 0.30f;
        float barSpace = 0.05f;
        float groupSpace = 0.35f;
        data.setBarWidth(barWidth);

        barChart.setData(data);
        barChart.getLegend().setEnabled(true);
        barChart.getAxisRight().setEnabled(false);
        barChart.getDescription().setEnabled(false);

        XAxis x = barChart.getXAxis();

        x.setValueFormatter(new IndexAxisValueFormatter(labels));
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setGranularity(1f);
        x.setLabelCount(labels.size());
        x.setDrawGridLines(false);
        x.setCenterAxisLabels(true);
        x.setYOffset(8f);

        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setSpaceTop(0f);
        barChart.getAxisLeft().setSpaceBottom(0f);
        barChart.getAxisLeft().setDrawZeroLine(true);

        float groupWidth = data.getGroupWidth(groupSpace, barSpace);
        float start = 0f;
        x.setAxisMinimum(start);
        x.setAxisMaximum(start + groupWidth * labels.size());
        barChart.groupBars(start, groupSpace, barSpace);

        barChart.setDragEnabled(list.size() > 3);

        if (list.size() > 3) {
            barChart.setVisibleXRangeMaximum(groupWidth * 3f);
        }

        barChart.setScaleEnabled(false);
        barChart.setExtraBottomOffset(14f);

        barChart.invalidate();
    }
}