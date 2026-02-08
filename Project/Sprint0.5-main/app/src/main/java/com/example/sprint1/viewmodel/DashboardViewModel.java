package com.example.sprint1.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprint1.model.Budget;
import com.example.sprint1.model.BudgetAnalytics;
import com.example.sprint1.model.Expense;
import com.example.sprint1.model.FirestoreHelper;

import java.util.ArrayList;
import java.util.List;

public class DashboardViewModel extends ViewModel {

    private final MutableLiveData<List<Budget>> budgetsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Expense>> expensesLiveData = new MutableLiveData<>();

    private final MutableLiveData<List<BudgetAnalytics>> analyticsLiveData =
            new MutableLiveData<>();

    public LiveData<List<BudgetAnalytics>> getAnalytics() {
        return analyticsLiveData;
    }

    public DashboardViewModel() {
        loadBudgets();
        loadExpenses();
    }

    private void loadBudgets() {
        FirestoreHelper.getInstance().getUserBudgets(
                budgets -> {
                    budgetsLiveData.setValue(budgets);
                    computeAnalytics();
                },
                exception -> Log.e("DashboardVM", "Failed to get budgets", exception)
        );
    }

    private void loadExpenses() {
        FirestoreHelper.getInstance().getUserExpenses(
                expenses -> {
                    expensesLiveData.setValue(expenses);
                    computeAnalytics();
                },
                exception -> Log.e("DashboardVM", "Failed to get expenses", exception)
        );
    }

    private void computeAnalytics() {
        List<Budget> budgets = budgetsLiveData.getValue();
        List<Expense> expenses = expensesLiveData.getValue();

        if (budgets == null || expenses == null) {
            return;
        }

        List<BudgetAnalytics> analytics = new ArrayList<>();

        for (Budget budget : budgets) {
            double spent = expenses.stream()
                    .filter(e -> e.getCategory() == budget.getCategory())
                    .mapToDouble(Expense::getAmount)
                    .sum();

            analytics.add(new BudgetAnalytics(
                    budget.getName(),
                    spent,
                    budget.getAmount()
            ));
        }

        analyticsLiveData.setValue(analytics);
    }
}
