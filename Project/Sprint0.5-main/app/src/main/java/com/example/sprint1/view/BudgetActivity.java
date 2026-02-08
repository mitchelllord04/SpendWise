package com.example.sprint1.view;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.widget.LinearLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.model.Budget;
import com.example.sprint1.model.BudgetResetManager;
import com.example.sprint1.model.Category;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.model.AppClockImpl;
import com.example.sprint1.model.Reminder;
import com.example.sprint1.viewmodel.ReminderRepository;
import com.example.sprint1.view.ReminderDialogFragment;


import com.example.sprint1.R;
import com.example.sprint1.model.Validation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;


public class BudgetActivity extends FinanceActivity {
    private ConstraintLayout form;
    private Button formButton;
    private Calendar selectedDate;
    private EditText dateField;
    private Button saveBudgetButton;
    private EditText nameField;
    private EditText amountField;
    private Spinner budgetCategorySpinner;
    private Spinner budgetFrequencySpinner;
    private RecyclerView budgetRecyclerView;
    private ReminderRepository reminderRepo;

    @SuppressWarnings("java:S1450") // Appease SonarQube
    private BudgetAdapter budgetAdapter;
    private List<Budget> budgetList;
    private AppClockImpl appClock;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat(
            "MM/dd/yyyy", Locale.getDefault()
    );

    // Wait until user exits calculator to display popups
    List<Reminder> pendingReminders = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_budget);

        // Remainder repo instantiation
        reminderRepo = new ReminderRepository();

        // Instantiate app clock
        appClock = AppClockImpl.getInstance(this);

        // Bind views to their XML counterparts
        setupViews();

        // Setup budget creation form
        setupForm();

        // Setup category spinner
        setupCategoryField();

        // Setup frequency spinner
        setupFrequencyField();

        // Setup RecyclerView for scrollable list of user budgets
        setupScrollableList();

        // Set simulated date
        setSimulatedDate();

        // Setup date field complete with DatePickerDialog
        setupDateField();

        // Setup and add onClickListener for save budget button
        setupSaveBudgetButton();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.budgets), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Bind views to their XML counterparts
     */
    private void setupViews() {
        ImageButton dashboardButton = findViewById(R.id.nav_dashboard);
        ImageButton expenseLogButton = findViewById(R.id.nav_expense_log);
        ImageButton budgetButton = findViewById(R.id.nav_budget);
        ImageButton savingsCircleButton = findViewById(R.id.nav_savings_circle);
        ImageButton chatbotButton = findViewById(R.id.nav_chatbot);
        ImageButton profileButton = findViewById(R.id.nav_profile);

        // Initialize bottom nav bar
        setupBottomNavBar(
                budgetButton,
                dashboardButton,
                expenseLogButton,
                budgetButton,
                savingsCircleButton,
                chatbotButton,
                profileButton
        );

        form = findViewById(R.id.budget_placeholderForm);
        formButton = findViewById(R.id.btn_form);
        budgetCategorySpinner = findViewById(R.id.budget_category_spinner);
        budgetFrequencySpinner = findViewById(R.id.budget_frequency_spinner);
        budgetRecyclerView = findViewById(R.id.budget_recycler_view);
        dateField = findViewById(R.id.budget_startdate_field);
        saveBudgetButton = findViewById(R.id.btn_create_budget);
        nameField = findViewById(R.id.budget_title_field);
        amountField = findViewById(R.id.budget_amount_field);
    }

    /**
     * Setup budget creation form and the button that opens it
     */
    private void setupForm() {


        formButton.setOnClickListener(f -> {
            form.setVisibility(form.getVisibility() == View.GONE ? View.VISIBLE : View.GONE);
            form.setClickable(!form.isClickable());
            form.setFocusable(!form.isFocusable());
            formButton.animate().rotation(
                    form.getVisibility() == View.GONE ? 0f : 45f
            ).setDuration(200).start();
        });
    }

    /**
     * Setup spinner for Category dropdown
     */
    private void setupCategoryField() {
        // Get all category values
        Category[] categories = Category.values();

        // Create an adapter from the category values
        ArrayAdapter<Category> adapter = new ArrayAdapter<Category>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        ) { // Center text inside of the spinner
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                ((TextView) v).setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                return v;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                ((TextView) v).setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                return v;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        budgetCategorySpinner.setAdapter(adapter);
    }

    /**
     * Setup spinner for Frequency dropdown
     */
    private void setupFrequencyField() {
        ArrayAdapter<Frequency> frequencyAdapter = new ArrayAdapter<Frequency>(
                this,
                android.R.layout.simple_spinner_item,
                Frequency.values()
        ) { // Center text inside of the spinner
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                ((TextView) v).setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                return v;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View v = super.getDropDownView(position, convertView, parent);
                ((TextView) v).setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                return v;
            }
        };
        frequencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        budgetFrequencySpinner.setAdapter(frequencyAdapter);
    }

    /**
     * Setup onClickListener for the save budget button on the budget creation form
     */
    private void setupSaveBudgetButton() {
        saveBudgetButton.setOnClickListener(v -> {


            Budget budget = validateFields();
            if (budget == null) {
                return;
            }

            Category category = (Category) budgetCategorySpinner.getSelectedItem();

            boolean duplicateFound = false;
            for (Budget existing : budgetList) {
                boolean sameCategory = existing.getCategory() == budget.getCategory();
                boolean sameFrequency = existing.getFrequency() == budget.getFrequency();
                if (sameCategory && sameFrequency && overlaps(existing)) {
                    duplicateFound = true;
                    break;
                }
            }

            if (duplicateFound) {
                Toast.makeText(this,
                        "A similar budget already exists. "
                                + "Please delete it first or pick another category.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            FirestoreHelper.getInstance().addBudget(budget);
            budgetAdapter.addBudget(budget);
            Collections.sort(
                    budgetList, (b1, b2) -> Long.compare(b2.getCreationTime(), b1.getCreationTime())
            );
            budgetAdapter.notifyDataSetChanged();

            Toast.makeText(this, "Budget added successfully!", Toast.LENGTH_SHORT).show();


            // Clear form fields (but keep date prefilled to simulated today)
            clearFields();

            // reset date to simulated today
            setSimulatedDate();
        });
    }

    boolean overlaps(Budget b) {
        Calendar end = Calendar.getInstance();
        end.setTimeInMillis(b.getDate());
        if (b.getFrequency() == Frequency.WEEKLY) {
            end.add(Calendar.DAY_OF_MONTH, 6);
        } else if (b.getFrequency() == Frequency.MONTHLY) {
            end.add(Calendar.MONTH, 1);
            end.add(Calendar.DAY_OF_MONTH, -1);
        }
        return !selectedDate.before(b.getDateAsCalendar()) && !selectedDate.after(end);
    }

    /**
     * Validate input fields when create button is pressed
     *
     * @return new Budget object if all fields are valid, null otherwise
     */
    private Budget validateFields() {
        String name = nameField.getText().toString().trim();
        for (Budget b : budgetList) {
            if (b.getName().equals(name)) {
                nameField.setError("That budget already exists!");
                nameField.requestFocus();
                return null;
            }
        }
        String amountText = amountField.getText().toString().trim();
        Category category = (Category) budgetCategorySpinner.getSelectedItem();
        Frequency frequency = (Frequency) budgetFrequencySpinner.getSelectedItem();

        if (frequency == Frequency.MONTHLY && selectedDate.get(Calendar.DAY_OF_MONTH) != 1) {
            Toast.makeText(
                    this,
                    "Monthly budgets must start on the first day of the month",
                    Toast.LENGTH_SHORT).show();

            dateField.setError("Monthly budgets must start on the first day of the month");
            dateField.requestFocus();
            return null;
        }

        if (name.isEmpty()) {
            nameField.setError("Budget name is required");
            nameField.requestFocus();
            return null;
        }

        // Ensure amount is non-null and positive
        Double amount = Validation.validAmount(amountText);

        // If validation method returned null, the amount is invalid
        if (amount == null) {
            amountField.setError("Invalid amount");
            amountField.requestFocus();
            return null;
        }

        if (selectedDate == null) {
            dateField.setError("Must select a date");
            dateField.requestFocus();
            return null;
        }

        return new Budget(
                name,
                amount,
                category,
                selectedDate.getTimeInMillis(),
                System.currentTimeMillis(),
                frequency.name(),
                frequency
        );
    }

    /**
     * Setup recyclerView used for displaying a scrollable list of user budgets
     */
    private void setupScrollableList() {
        budgetList = new ArrayList<>();
        budgetAdapter = new BudgetAdapter(budgetList);
        budgetRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        budgetRecyclerView.setAdapter(budgetAdapter);
        refreshBudgets();

        setupBudgetDetails();
    }

    /**
     * Setup budget details popup screen
     */
    private void setupBudgetDetails() {
        budgetAdapter.setOnBudgetClickListener(budget -> {
            // Build custom popup
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Budget Details");

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(50, 40, 50, 10);

            // Budget information text
            TextView details = new TextView(this);
            details.setText(String.format(
                    "Name: %s%n%nAmount: $%.2f%n%nCategory: %s%n%nFrequency: %s%n%nStart Date: %s",
                    budget.getName(),
                    budget.getAmount(),
                    budget.getCategory(),
                    budget.getFrequency(),
                    dateFormat.format(budget.getDateAsCalendar().getTime())
            ));

            // Progress bar representing budget progress (spent / amount * 100)
            ProgressBar progressBar = new ProgressBar(
                    this, null, android.R.attr.progressBarStyleHorizontal
            );
            progressBar.setMax(100);

            TextView progressText = new TextView(this);

            // Budget progress as a percentage
            double progress = budget.getProgress() * 100.0;
            if (progress < 0) {
                progress = 0;
            }

            if (progress > 100) {
                progress = 100;
            }

            progressBar.setProgress((int) progress);
            progressText.setText(String.format(Locale.getDefault(), "%.1f%% used", progress));

            TextView calc = new TextView(this);
            calc.setText("\nCalculator");
            calc.setTextColor(android.graphics.Color.BLUE);

            layout.addView(details);
            layout.addView(progressBar);
            layout.addView(progressText);
            layout.addView(calc);
            builder.setView(layout);
            builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());

            AlertDialog dialog = builder.create();
            
            setUpCalculator(calc, budget, dialog);
            
            dialog.show();
        });
    }

    /**
     * Setup calculator button
     *
     * @param calc Textview that acts as the button that opens the calculator
     * @param budget The budget to operate on
     * @param parentDialog The parent budget details dialog to dismiss after updates
     */
    private void setUpCalculator(TextView calc, Budget budget, AlertDialog parentDialog) {
        calc.setOnClickListener(c -> {
            LayoutInflater inflater = LayoutInflater.from(this);
            View dialogView = inflater.inflate(R.layout.budget_calculator, null);

            EditText totalBudgetField = dialogView.findViewById(R.id.totalBudget);
            EditText spentField = dialogView.findViewById(R.id.spentToDate);
            EditText remainingField = dialogView.findViewById(R.id.remaining);
            Button computeButton = dialogView.findViewById(R.id.computeButton);

            AlertDialog.Builder builder2 = new AlertDialog.Builder(this);
            builder2.setTitle("Budget Calculator");
            builder2.setView(dialogView);
            builder2.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

            // Set onClickListener for compute button
            setUpComputeBtn(
                    computeButton,
                    totalBudgetField,
                    spentField,
                    remainingField,
                    budget,
                    parentDialog
            );

            AlertDialog dialog = builder2.create();
            dialog.show();

            dialog.setOnDismissListener(dlg -> {
                for (Reminder r : pendingReminders) {
                    PopupManager.getInstance().enqueue(BudgetActivity.this, r);
                }
                pendingReminders.clear();
            });
        });
    }

    // Setup compute button for budget calculator
    private void setUpComputeBtn(Button computeButton,
                                 EditText totalBudgetField,
                                 EditText spentField,
                                 EditText remainingField,
                                 Budget budget,
                                 AlertDialog parentDialog) {
        computeButton.setOnClickListener(p -> {
            String totalText = totalBudgetField.getText().toString();
            String spentText = spentField.getText().toString();
            String remainingText = remainingField.getText().toString();

            double total = totalText.isEmpty() ? -1 : Double.parseDouble(totalText);
            double spent = spentText.isEmpty() ? -1 : Double.parseDouble(spentText);
            double remaining = remainingText.isEmpty()
                    ? -1 : Double.parseDouble(remainingText);

            if (total >= 0 && spent >= 0 && remaining < 0) {
                double computedRemaining = total - spent;
                remainingField.setText(String.valueOf(computedRemaining));

                budget.setAmount(total);
                budget.setSpent(spent);
                FirestoreHelper.getInstance().updateBudget(budget);
                budgetAdapter.notifyDataSetChanged();
                
                Toast.makeText(this, "Budget updated! Reopen to see updated progress.", Toast.LENGTH_SHORT).show();
                parentDialog.dismiss();

            } else if (total >= 0 && remaining >= 0 && spent < 0) {
                double computedSpent = total - remaining;
                spentField.setText(String.valueOf(computedSpent));

                budget.setSpent(computedSpent);
                budget.setAmount(total);
                FirestoreHelper.getInstance().updateBudget(budget);
                budgetAdapter.notifyDataSetChanged();
                
                Toast.makeText(this, "Budget updated! Reopen to see updated progress.", Toast.LENGTH_SHORT).show();
                parentDialog.dismiss();

            } else if (spent >= 0 && remaining >= 0 && total < 0) {
                double computedTotal = spent + remaining;
                totalBudgetField.setText(String.valueOf(computedTotal));

                budget.setAmount(computedTotal);
                budget.setSpent(spent);
                FirestoreHelper.getInstance().updateBudget(budget);
                budgetAdapter.notifyDataSetChanged();
                
                Toast.makeText(this, "Budget updated! Reopen to see updated progress.", Toast.LENGTH_SHORT).show();
                parentDialog.dismiss();

            } else {
                Toast.makeText(this, "Enter exactly two values", Toast.LENGTH_SHORT).show();
                return;
            }

            double pct = 0.0;
            double amount = budget.getAmount();
            double spentAmt = budget.getSpent();

            if (amount > 0) pct = spentAmt / amount;

            if (pct >= 0.85 && pct <= 1.0) {
                pendingReminders.add(new Reminder(
                        UUID.randomUUID().toString(),
                        Reminder.Type.BUDGET_THRESHOLD,
                        "Budget near limit",
                        "You've reached " + (int)(pct * 100) + "% of your budget \"" + budget.getName() + "\".",
                        budget.getBudgetId()
                ));
            } else if (pct > 1.0) {
                pendingReminders.add(new Reminder(
                        UUID.randomUUID().toString(),
                        Reminder.Type.BUDGET_THRESHOLD,
                        "Budget over limit",
                        "You've exceeded the spending limit of your budget \"" + budget.getName() + "\".",
                        budget.getBudgetId()
                ));
            }
        });
    }

    /**
     * Refresh scrollable list of user budgets when updated
     */
    private void refreshBudgets() {
        FirestoreHelper.getInstance().getUserBudgets(budgets -> {
            budgetList.clear();
            budgetList.addAll(budgets);
            BudgetResetManager.checkAndResetBudgets(budgetList);
            Collections.sort(budgetList, (b1, b2) -> Long.compare(b2.getDate(), b1.getDate()));
            budgetAdapter.notifyDataSetChanged();
        }, e -> Log.e("Budget", "Failed to get budgets", e));
    }

    /**
     * Sets up the date editText field.
     * Adds onClickListeners and implements DatePickerDialog
     */
    private void setupDateField() {
        // No keyboard; tap to pick
        dateField.setFocusable(false);
        dateField.setClickable(true);


        // Picking a date instead of manually typing it
        dateField.setOnClickListener(v -> {
            // init from the currently selected date (what’s in the field)
            int year  = selectedDate.get(Calendar.YEAR);
            int month = selectedDate.get(Calendar.MONTH);
            int day   = selectedDate.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        selectedDate.set(selectedYear, selectedMonth, selectedDay, 0, 0, 0);
                        selectedDate.set(Calendar.MILLISECOND, 0);
                        dateField.setText(dateFormat.format(selectedDate.getTime()));
                    },
                    year, month, day
            );

            // cap to simulated "today"
            Calendar simNow = appClock.getCurrentDate();
            Calendar max = Calendar.getInstance();
            max.set(
                    simNow.get(Calendar.YEAR),
                    simNow.get(Calendar.MONTH),
                    simNow.get(Calendar.DAY_OF_MONTH),
                    0, 0, 0
            );

            max.set(Calendar.MILLISECOND, 0);
            datePicker.getDatePicker().setMaxDate(max.getTimeInMillis());

            datePicker.show();
        });
    }

    /**
     * Prefills the date field with the current simulated date from AppClock
     */
    private void setSimulatedDate() {
        Calendar sim = appClock.getCurrentDate();
        selectedDate = Calendar.getInstance();
        selectedDate.set(
                sim.get(Calendar.YEAR),
                sim.get(Calendar.MONTH),
                sim.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
        );
        selectedDate.set(Calendar.MILLISECOND, 0);
        dateField.setText(dateFormat.format(selectedDate.getTime()));
    }

    /**
     * Clear input fields after a budget has been created
     */
    private void clearFields() {
        nameField.setText("");
        amountField.setText("");
        budgetCategorySpinner.setSelection(0);
        budgetFrequencySpinner.setSelection(0);

        form.setVisibility(View.GONE);
        formButton.animate().rotation(
                form.getVisibility() == View.GONE ? 0f : 45f
        ).setDuration(200).start();

    }
}
