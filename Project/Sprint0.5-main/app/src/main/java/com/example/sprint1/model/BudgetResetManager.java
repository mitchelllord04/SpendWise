package com.example.sprint1.model;

import java.util.Calendar;
import java.util.List;


public class BudgetResetManager {

    private BudgetResetManager() {
        // Hide implicit public constructor
    }

    public static int checkAndResetBudgets(List<Budget> budgets, long currentTime) {
        int resetCount = 0;
        
        for (Budget budget : budgets) {
            if (shouldResetBudget(budget, currentTime)) {
                budget.resetAmount();
                resetCount++;
            }
        }
        
        return resetCount;
    }

    public static int checkAndResetBudgets(List<Budget> budgets) {
        return checkAndResetBudgets(budgets, System.currentTimeMillis());
    }

    public static boolean shouldResetBudget(Budget budget, long currentTime) {
        if (budget.getFrequency() == null) {
            return false;
        }

        if (budget.getOriginalAmount() == 0.0 && budget.getAmount() > 0) {
            budget.setOriginalAmount(budget.getAmount());
        }

        long lastResetTime = budget.getLastResetDate();
        if (lastResetTime == 0) {
            budget.setLastResetDate(budget.getDate());
            lastResetTime = budget.getDate();
        }
        
        Calendar lastReset = Calendar.getInstance();
        lastReset.setTimeInMillis(lastResetTime);
        Calendar current = Calendar.getInstance();
        current.setTimeInMillis(currentTime);

        Frequency freq = budget.getFrequency();
        if (freq == Frequency.DAILY) {
            return newDay(lastReset, current);
        } else if (freq == Frequency.WEEKLY) {
            return newWeek(lastReset, current);
        } else if (freq == Frequency.MONTHLY) {
            return newMonth(lastReset, current);
        } else if (freq == Frequency.YEARLY) {
            return newYear(lastReset, current);
        } else {
            return false;
        }

    }

    

    private static boolean newDay(Calendar lastReset, Calendar current) {
        return lastReset.get(Calendar.YEAR) != current.get(Calendar.YEAR)
                || lastReset.get(Calendar.DAY_OF_YEAR) != current.get(Calendar.DAY_OF_YEAR);
    }
    

    private static boolean newWeek(Calendar lastReset, Calendar current) {
        return lastReset.get(Calendar.YEAR) != current.get(Calendar.YEAR)
                || lastReset.get(Calendar.WEEK_OF_YEAR) != current.get(Calendar.WEEK_OF_YEAR);
    }
    

    private static boolean newMonth(Calendar lastReset, Calendar current) {
        return lastReset.get(Calendar.YEAR) != current.get(Calendar.YEAR)
                || lastReset.get(Calendar.MONTH) != current.get(Calendar.MONTH);
    }

    private static boolean newYear(Calendar lastReset, Calendar current) {
        return lastReset.get(Calendar.YEAR) != current.get(Calendar.YEAR);
    }
    

}