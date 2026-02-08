package com.example.sprint1.viewmodel;

import com.example.sprint1.model.ChatCommand;
import com.example.sprint1.model.Expense;
import com.example.sprint1.model.FirestoreHelper;

public class SummarizeSpendingCommand implements ChatCommand {

    @Override
    public void execute(String range) {
        FirestoreHelper.getInstance().getUserExpenses(
                expenses -> {
                    double total = calculate(expenses, range);
                    String response = formatMessage(total, range);
                },
                error -> { }
        );
    }

    private double calculate(java.util.List<Expense> expenses, String range) {
        long now = System.currentTimeMillis();
        long target;

        switch (range) {
            case "last7":
                target = now - (7L * 24 * 60 * 60 * 1000);
                break;
            case "lastMonth":
                target = now - (30L * 24 * 60 * 60 * 1000);
                break;
            default:
                java.util.Calendar start = java.util.Calendar.getInstance();
                start.set(java.util.Calendar.DAY_OF_MONTH, 1);
                target = start.getTimeInMillis();
                break;
        }

        double total = 0;
        for (Expense e : expenses) {
            if (e.getDate() >= target) {
                total += e.getAmount();
            }
        }
        return total;
    }

    private String formatMessage(double total, String range) {
        switch (range) {
            case "last7":
                return "You spent $" + total + " in the last 7 days.";
            case "lastMonth":
                return "Last month's total spending was $" + total + ".";
            default:
                return "This month's spending so far is $" + total + ".";
        }
    }
}
