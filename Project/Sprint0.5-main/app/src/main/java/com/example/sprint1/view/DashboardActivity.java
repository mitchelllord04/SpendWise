package com.example.sprint1.view;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Button;
import android.app.DatePickerDialog;
import android.widget.TextView;
import android.widget.ScrollView;

import com.example.sprint1.model.ChartFactory;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.utils.ColorTemplate;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprint1.R;
import com.example.sprint1.model.AppClockImpl;
import com.example.sprint1.model.Budget;
import com.example.sprint1.model.BudgetAnalytics;
import com.example.sprint1.model.BudgetResetManager;
import com.example.sprint1.model.Expense;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.viewmodel.DashboardViewModel;
import com.example.sprint1.viewmodel.ReminderRepository;
import com.github.mikephil.charting.charts.BarChart;

import java.util.Calendar;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import android.util.Log;
import android.widget.LinearLayout;

public class DashboardActivity extends FinanceActivity implements ReminderDialogFragment.ReminderActionListener {
    private ImageButton dashboardBtn;
    private ImageButton expenseLogBtn;
    private ImageButton budgetBtn;
    private ImageButton savingsCircleBtn;
    private ImageButton chatbotBtn;
    private ImageButton profileBtn;
    private Button logoutBtn;

    private ImageButton calendarBtn;
    private TextView headerText;
    private AppClockImpl clock;
    private List<Budget> budgets = new ArrayList<>();
    private List<Expense> expenses = new ArrayList<>();
    private boolean budgetsLoaded = false;
    private boolean expensesLoaded = false;
    private Button showBudgetsBtn;
    private ScrollView popupBudgets;
    private LinearLayout budgetContainer;
    private boolean isPopupVisible = false;

    private BarChart barChart;
    private DashboardViewModel viewModel;
    private PieChart pieChart;

    private ReminderRepository reminderRepo;
    private final Set<String> seenReminders = new HashSet<>();

    private static final String DASHBOARD_ACTIVITY = "DashboardActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        clock = AppClockImpl.getInstance(this);

        reminderRepo = new ReminderRepository();

        setupViews();

        getBudgetsFromFirebase();
        getExpensesFromFirebase();

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        viewModel.getAnalytics().observe(this, analytics -> {
            if (analytics == null) return;
            Log.d("DashboardActivity", "Analytics data updated: " + analytics.size());
            updateBarChart(analytics);
            updatePieChart(analytics);
        });

        setupReminderObservers();

        refreshHeaderText();

        setupBtns();

        setupBottomNavBar(
                dashboardBtn,
                dashboardBtn,
                expenseLogBtn,
                budgetBtn,
                savingsCircleBtn,
                chatbotBtn,
                profileBtn
        );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dashboard), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private boolean hasShownMissedExpense() {
        return getSharedPreferences("reminders", MODE_PRIVATE)
                .getBoolean("missed_expense_shown", false);
    }

    private void markMissedExpenseShown() {
        getSharedPreferences("reminders", MODE_PRIVATE)
                .edit()
                .putBoolean("missed_expense_shown", true)
                .apply();
    }

    private void setupReminderObservers() {
        reminderRepo.observeMissedExpenseReminder().observe(this, reminder -> {
            if (reminder == null) return;

            if (!hasShownMissedExpense()) {
                markMissedExpenseShown();
                PopupManager.getInstance().enqueue(this, reminder);
            }
        });
    }

    private void doLogout() {
        getSharedPreferences("reminders", MODE_PRIVATE)
                .edit()
                .clear()
                .apply();

        Intent loginIntent = new Intent(this, LoginActivity.class);
        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(loginIntent);
        finish();
    }

    private void refreshHeaderText() {
        if (clock.isOverridden()) {
            Calendar currentDate = clock.getCurrentDate();
            String formattedDate = String.format("%04d-%02d-%02d",
                    currentDate.get(Calendar.YEAR),
                    currentDate.get(Calendar.MONTH) + 1,
                    currentDate.get(Calendar.DAY_OF_MONTH));
            headerText.setText("Dashboard — " + formattedDate + " (tap to reset)");
        } else {
            headerText.setText("Dashboard");
        }
    }

    private void checkAndResetBudgets() {
        if (budgets == null || budgets.isEmpty()) {
            return;
        }

        long currentTime = clock.getCurrentDate().getTimeInMillis();
        int resetsPerformed = BudgetResetManager.checkAndResetBudgets(budgets, currentTime);

        if (resetsPerformed > 0) {
            Log.d(DASHBOARD_ACTIVITY, "Reset " + resetsPerformed + " budget(s)");
            for (Budget budget : budgets) {
                FirestoreHelper.getInstance().updateBudget(budget);
            }
        }
    }

    private void calculateRemainingBudgetAmounts() {
        if (budgets == null || budgets.isEmpty() || expenses == null) {
            return;
        }

        long currentTime = clock.getCurrentDate().getTimeInMillis();

        for (Budget budget : budgets) {
            if (budget.getDate() > currentTime) {
                continue;
            }

            double remainingAmount = budget.getOriginalAmount();
            if (remainingAmount == 0.0) {
                remainingAmount = budget.getAmount();
            }

            long periodStart = getBudgetPeriodStart(budget, currentTime);

            double totalExpensesInPeriod = 0.0;
            for (Expense expense : expenses) {
                if (expense.getCategory() == budget.getCategory()
                        && expense.getDate() >= periodStart
                        && expense.getDate() <= currentTime) {
                    totalExpensesInPeriod += expense.getAmount();
                }
            }

            budget.setAmount(Math.max(0, remainingAmount - totalExpensesInPeriod));
        }
    }

    private void setupViews() {
        headerText = findViewById(R.id.page_header);
        dashboardBtn = findViewById(R.id.nav_dashboard);
        expenseLogBtn = findViewById(R.id.nav_expense_log);
        budgetBtn = findViewById(R.id.nav_budget);
        savingsCircleBtn = findViewById(R.id.nav_savings_circle);
        chatbotBtn = findViewById(R.id.nav_chatbot);
        profileBtn = findViewById(R.id.nav_profile);
        logoutBtn = findViewById(R.id.logout_button);
        calendarBtn = findViewById(R.id.btnCalendar);
        showBudgetsBtn = findViewById(R.id.btn_remaining_budgets);
        popupBudgets = findViewById(R.id.popup_remaining_budgets);
        budgetContainer = findViewById(R.id.budget_container);
        barChart = findViewById(R.id.budgetBarChart);
        pieChart = findViewById(R.id.expensePieChart);
    }

    private void setupBtns() {
        calendarBtn.setOnClickListener(v -> {
            Calendar currentDate = clock.getCurrentDate();
            DatePickerDialog dateDialog = new DatePickerDialog(
                    DashboardActivity.this,
                    (view, year, month, day) -> {
                        Calendar newDate = Calendar.getInstance();
                        newDate.set(year, month, day);
                        clock.setCurrentDate(newDate);
                        refreshHeaderText();
                    },
                    currentDate.get(Calendar.YEAR),
                    currentDate.get(Calendar.MONTH),
                    currentDate.get(Calendar.DAY_OF_MONTH)
            );
            dateDialog.show();
        });

        headerText.setOnClickListener(v -> {
            if (clock.isOverridden()) {
                clock.resetToToday();
                refreshHeaderText();
            }
        });

        logoutBtn.setOnClickListener(v -> doLogout());

        showBudgetsBtn.setOnClickListener(v -> {
            checkAndResetBudgets();
            calculateRemainingBudgetAmounts();
            toggleBudgetPopup();
        });
    }

    private void updateBarChart(List<BudgetAnalytics> list) {
        ChartFactory.getStrategy("BAR").generateChartData(list, barChart);
    }

    private long getBudgetPeriodStart(Budget budget, long currentTime) {
        Calendar current = Calendar.getInstance();
        current.setTimeInMillis(currentTime);
        Calendar periodStart = Calendar.getInstance();
        periodStart.setTimeInMillis(currentTime);

        switch (budget.getFrequency()) {
            case DAILY:
                periodStart.set(Calendar.HOUR_OF_DAY, 0);
                periodStart.set(Calendar.MINUTE, 0);
                periodStart.set(Calendar.SECOND, 0);
                periodStart.set(Calendar.MILLISECOND, 0);
                break;
            case WEEKLY:
                periodStart.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
                periodStart.set(Calendar.HOUR_OF_DAY, 0);
                break;
            case MONTHLY:
                periodStart.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case YEARLY:
                periodStart.set(Calendar.DAY_OF_YEAR, 1);
                break;
            default:
                break;
        }

        return periodStart.getTimeInMillis();
    }

    private String getFrequencyDescription(Frequency frequency) {
        if (frequency == null) {
            return "No reset schedule";
        }

        switch (frequency) {
            case DAILY: return "Daily";
            case WEEKLY: return "Weekly";
            case MONTHLY: return "Monthly";
            case YEARLY: return "Yearly";
            default: return "Unknown";
        }
    }

    private void getBudgetsFromFirebase() {
        FirestoreHelper.getInstance().getUserBudgets(budgetResults -> {
            budgets.clear();
            budgets.addAll(budgetResults);
            Collections.sort(budgets, (budget1, budget2) ->
                    Long.compare(budget2.getDate(), budget1.getDate()));
            budgetsLoaded = true;
            checkAndResetBudgets();
            if (expensesLoaded) {
                calculateRemainingBudgetAmounts();
            }
        }, error -> Log.e(DASHBOARD_ACTIVITY, "Error loading budgets", error));
    }

    private void getExpensesFromFirebase() {
        FirestoreHelper.getInstance().getUserExpenses(expenseResults -> {
            expenses.clear();
            expenses.addAll(expenseResults);
            Collections.sort(expenses, (expense1, expense2) ->
                    Long.compare(expense2.getDate(), expense1.getDate()));
            expensesLoaded = true;
            if (budgetsLoaded) {
                calculateRemainingBudgetAmounts();
            }
        }, error -> Log.e(DASHBOARD_ACTIVITY, "Error loading expenses", error));
    }

    private Budget getBudgetForExpense(Expense exp) {
        if (budgets == null || budgets.isEmpty()) {
            return null;
        }
        for (Budget b : budgets) {
            if (b.getCategory() == exp.getCategory()) {
                return b;
            }
        }
        return null;
    }

    public double deductExpenseFromBudget(Expense expense) {
        Budget targetBudget = getBudgetForExpense(expense);

        if (targetBudget == null) {
            Log.w("BudgetChecker", "No budget found for category: " + expense.getCategory());
            return -1;
        }
        double currentBudgetAmount = targetBudget.getAmount();
        double expenseAmount = expense.getAmount();

        if (currentBudgetAmount < expenseAmount) {
            Log.e("BudgetChecker", String.format(
                    "Budget exceeded! Current: $%.2f, Trying to spend: $%.2f",
                    currentBudgetAmount, expenseAmount
            ));
            return -1;
        }

        double newAmount = currentBudgetAmount - expenseAmount;
        targetBudget.setAmount(newAmount);

        return newAmount;
    }

    private void toggleBudgetPopup() {
        if (isPopupVisible) {
            popupBudgets.setVisibility(View.GONE);
            isPopupVisible = false;
        } else {
            populateBudgetList();
            popupBudgets.setVisibility(View.VISIBLE);
            isPopupVisible = true;
        }
    }

    private void populateBudgetList() {
        budgetContainer.removeAllViews();

        if (budgets != null && !budgets.isEmpty()) {
            long currentSelectedTime = clock.getCurrentDate().getTimeInMillis();
            boolean hasActiveBudgets = false;

            for (Budget budget : budgets) {
                if (budget.getDate() > currentSelectedTime) {
                    continue;
                }

                hasActiveBudgets = true;
                TextView budgetItem = new TextView(this);

                double originalAmount = budget.getOriginalAmount();
                if (originalAmount == 0.0) {
                    originalAmount = budget.getAmount();
                }

                String budgetText = String.format("%s%nRemaining: $%.2f / $%.2f%nResets: %s",
                        budget.getName(),
                        budget.getAmount(),
                        originalAmount,
                        getFrequencyDescription(budget.getFrequency()));
                budgetItem.setText(budgetText);

                budgetItem.setPadding(24, 16, 24, 16);
                budgetItem.setTextSize(16);
                budgetItem.setTextColor(0xFFFFFFFF);
                budgetItem.setBackgroundColor(0xFF666666);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 12);
                budgetItem.setLayoutParams(params);

                budgetContainer.addView(budgetItem);
            }

            if (!hasActiveBudgets) {
                TextView noActiveBudgetsMessage = new TextView(this);
                noActiveBudgetsMessage.setText("No active budgets for selected date");
                noActiveBudgetsMessage.setPadding(24, 16, 24, 16);
                noActiveBudgetsMessage.setTextSize(16);
                noActiveBudgetsMessage.setTextColor(0xFFFFFFFF);
                noActiveBudgetsMessage.setBackgroundColor(0xFF666666);
                budgetContainer.addView(noActiveBudgetsMessage);
            }
        } else {
            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("No budgets available");
            emptyMessage.setPadding(24, 16, 24, 16);
            emptyMessage.setTextSize(16);
            emptyMessage.setTextColor(0xFFFFFFFF);
            emptyMessage.setBackgroundColor(0xFF666666);
            budgetContainer.addView(emptyMessage);
        }
    }

    private void updatePieChart(List<BudgetAnalytics> list) {
        ChartFactory.getStrategy("PIE").generateChartData(list, pieChart);
        updateLegendUI(list);
    }

    private void updateLegendUI(List<BudgetAnalytics> list) {
        LinearLayout legendContainer = findViewById(R.id.pie_chart_legend_container);
        legendContainer.removeAllViews();

        int[] colors = ColorTemplate.MATERIAL_COLORS;
        int colorIndex = 0;

        for (BudgetAnalytics b : list) {
            if (b.getSpent() <= 0) {
                continue;
            }

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setPadding(0, 4, 0, 4);

            View colorBox = new View(this);
            colorBox.setBackgroundColor(colors[colorIndex++ % colors.length]);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(30, 30);
            params.setMargins(0, 0, 16, 0);
            colorBox.setLayoutParams(params);

            TextView label = new TextView(this);
            label.setText(b.getName());
            label.setTextSize(11f);
            label.setTextColor(Color.DKGRAY);

            item.addView(colorBox);
            item.addView(label);
            legendContainer.addView(item);
        }
    }

    @Override
    public void onReminderView(String payload) {
        if (payload == null) {
            Intent i = new Intent(this, ExpenseLogActivity.class);
            startActivity(i);
            return;
        }
    }
}