package com.example.sprint1.view;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.model.Budget;
import com.example.sprint1.model.BudgetResetManager;
import com.example.sprint1.model.Category;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sprint1.R;
import com.example.sprint1.model.Contribution;
import com.example.sprint1.model.Expense;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.AppClockImpl;
import com.example.sprint1.model.Group;
import com.example.sprint1.model.Reminder;
import com.example.sprint1.model.Validation;
import com.example.sprint1.viewmodel.GroupViewModel;
import com.example.sprint1.viewmodel.ReminderRepository;
import com.google.firebase.auth.FirebaseAuth;


import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Set;
import java.util.UUID;


public class ExpenseLogActivity extends FinanceActivity implements ReminderDialogFragment.ReminderActionListener {
    // Form items
    private Button formButton;
    private ConstraintLayout form;
    private EditText expenseNameField;
    private EditText amountField;
    private Spinner categoryField;
    private EditText dateField;
    private Calendar selectedDate;
    private EditText notesField;
    private Button create;
    private ArrayAdapter<Category> adapter;

    // Linked group items
    private Spinner groupField;
    private ArrayAdapter<Group> groupAdapter;
    private final List<Group> userGroups = new ArrayList<>();

    // Nav bar items
    private ImageButton dashboardButton;
    private ImageButton expenseLogButton;
    private ImageButton budgetButton;
    private ImageButton savingsCircleButton;
    private ImageButton chatbotButton;
    private ImageButton profileButton;

    // Scrollable list items
    private ExpenseAdapter expenseAdapter;
    private RecyclerView expenseRecyclerView;
    private List<Expense> expenseList;

    // Simulated date items
    private AppClockImpl appClock;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy",
            Locale.getDefault());

    private ReminderRepository reminderRepo;
    private final Set<String> seenReminders = new HashSet<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_expense_log);

        // Instantiate app clock
        appClock = AppClockImpl.getInstance(this);

        // Find corresponding layout views in res folder
        setViews();

        // Setup expense logging form button
        setUpFormButton();

        // Setup category spinner
        setUpCategoryField();

        // Setup spinner for linked group
        setUpLinkedGroupField();

        // Setup RecyclerView for scrollable list
        setUpScrollableList();

        // Set simulated date
        setSimulatedDate();

        // Setup date field and provide an onClickListener for it
        setUpDateField();

        // Setup create button and provide an onClickListener for it
        setupCreateButton();

        // Initialize bottom nav bar
        setupBottomNavBar(
                expenseLogButton,
                dashboardButton,
                expenseLogButton,
                budgetButton,
                savingsCircleButton,
                chatbotButton,
                profileButton
        );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.expense_log), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Bind views to their XML counterparts
     */
    private void setViews() {
        formButton = findViewById(R.id.btn_form);
        form = findViewById(R.id.expense_log_placeholderForm);
        expenseNameField = findViewById(R.id.expense_name_field);
        amountField = findViewById(R.id.amount_field);
        categoryField = findViewById(R.id.category_field);
        dateField = findViewById(R.id.date_field);
        notesField = findViewById(R.id.notes_field);
        create = findViewById(R.id.btn_create);
        groupField = findViewById(R.id.group_field);
        expenseRecyclerView = findViewById(R.id.expense_recycler_view);
        dashboardButton = findViewById(R.id.nav_dashboard);
        expenseLogButton = findViewById(R.id.nav_expense_log);
        budgetButton = findViewById(R.id.nav_budget);
        savingsCircleButton = findViewById(R.id.nav_savings_circle);
        chatbotButton = findViewById(R.id.nav_chatbot);
        profileButton = findViewById(R.id.nav_profile);
    }

    /**
     * Setup expense log form button and add an onClickListener for it
     */
    private void setUpFormButton() {
        formButton.setOnClickListener(f -> {
            form.setVisibility(form.getVisibility() == View.GONE ? View.VISIBLE : View.GONE);
            form.setClickable(!form.isClickable());
            form.setFocusable(!form.isFocusable());
            formButton.animate().rotation(form.getVisibility() == View.GONE ? 0f : 45f).setDuration(200).start();
        });
    }

    /**
     * Setup spinner for Category dropdown
     */
    private void setUpCategoryField() {
        // Get all enum values
        Category[] categories = Category.values();

        // Create an ArrayAdapter using the enum values
        adapter = new ArrayAdapter<Category>(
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

        // Apply the adapter to the spinner
        categoryField.setAdapter(adapter);
    }

    private void setUpLinkedGroupField() {
        GroupViewModel groupViewModel =
                new ViewModelProvider(this).get(GroupViewModel.class);

        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        groupViewModel.loadUserGroups(email);

        groupViewModel.getGroupsLiveData().observe(this, groups -> {
            userGroups.clear();

            Group noGroup = new Group();
            noGroup.setName("No linked group");
            noGroup.setId(null);
            userGroups.add(noGroup);

            if (groups != null) userGroups.addAll(groups);

            if (groupAdapter == null) {
                groupAdapter = new ArrayAdapter<Group>(
                        this,
                        android.R.layout.simple_spinner_item,
                        userGroups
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

                groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                groupField.setAdapter(groupAdapter);
            } else {
                groupAdapter.notifyDataSetChanged();
            }
        });
    }

    /**
     * Setup recyclerView used for displaying a scrollable list of user expenses
     */
    private void setUpScrollableList() {
        expenseList = new ArrayList<>();
        expenseAdapter = new ExpenseAdapter(expenseList);

        expenseRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        expenseRecyclerView.setAdapter(expenseAdapter);

        refreshExpenses();
    }

    /**
     * Refresh scrollable list of user expenses when updated
     */
    private void refreshExpenses() {
        FirestoreHelper.getInstance().getUserExpenses(expenses -> {
            expenseList.clear();
            expenseList.addAll(expenses);
            Collections.sort(expenseList, (e1, e2) -> Long.compare(e2.getDate(), e1.getDate()));
            expenseAdapter.notifyDataSetChanged();
        }, e -> Log.e("ExpenseLog", "Failed to get expenses", e));
    }

    /**
     * Setup onClickListener for the create button on the expense creation form
     */
    private void setupCreateButton() {
        create.setOnClickListener(c -> {
            String expenseName = expenseNameField.getText().toString().trim();
            if (expenseName.isEmpty()) {
                expenseNameField.setError("Expense name is required");
                expenseNameField.requestFocus();
                return;
            }

            String amountText = amountField.getText().toString().trim();

            // Ensure amount is not null and positive
            Double amount = Validation.validAmount(amountText);

            // If validation method returned null, the amount is invalid
            if (amount == null) {
                amountField.setError("Invalid amount");
                amountField.requestFocus();
                return;
            }

            FirestoreHelper.getInstance().addToTotal(amount);


            Category category = (Category) categoryField.getSelectedItem();

            Group selectedGroup = (Group) groupField.getSelectedItem();
            String groupId = selectedGroup != null ? selectedGroup.getId() : null;

            FirestoreHelper.getInstance().getUserBudgets(budgets -> {
                BudgetResetManager.checkAndResetBudgets(budgets);

                for (Budget b : budgets) {
                    if (b.getCategory() == category
                            && Validation.dateIsOnOrAfter(selectedDate, b.getDateAsCalendar())) {
                        b.addExpenseAmount(amount);
                        FirestoreHelper.getInstance().updateBudget(b);

                        double pct = b.getSpent() / b.getAmount();

                        if (pct >= 0.85 && pct <= 1.0) {
                            PopupManager.getInstance().enqueue(
                                    ExpenseLogActivity.this,
                                    new Reminder(
                                            UUID.randomUUID().toString(),
                                            Reminder.Type.BUDGET_THRESHOLD,
                                            "Budget near limit",
                                            "You've reached " + (int)(pct * 100) + "% of your budget \"" + b.getName() + "\".",
                                            b.getBudgetId()
                                    )
                            );
                        } else if (pct > 1.0) {
                            PopupManager.getInstance().enqueue(
                                    ExpenseLogActivity.this,
                                    new Reminder(
                                            UUID.randomUUID().toString(),
                                            Reminder.Type.BUDGET_THRESHOLD,
                                            "Budget over limit",
                                            "You've exceeded the spending limit of your budget \"" + b.getName() + "\".",
                                            b.getBudgetId()
                                    )
                            );
                        }
                    }
                }

            }, e -> Log.e("Budget", "Failed to get budgets", e));

            if (selectedDate == null) {
                dateField.setError("Must select a date");
                dateField.requestFocus();
                return;
            }

            String notes = notesField.getText().toString().trim();

            Expense newUserExpense = new Expense(
                    expenseName,
                    amount,
                    category,
                    selectedDate.getTimeInMillis(),
                    notes,
                    groupId
            );

            FirestoreHelper.getInstance().addExpense(newUserExpense);

            expenseAdapter.addExpense(newUserExpense);
            Collections.sort(expenseList, (e1, e2) -> Long.compare(e2.getDate(), e1.getDate()));
            adapter.notifyDataSetChanged();

            // Reset all fields after adding
            expenseNameField.setText("");
            amountField.setText("");
            categoryField.setSelection(0);
            selectedDate = null;
            notesField.setText("");
            dateField.setText("");
            form.setVisibility(View.GONE);
            formButton.animate().rotation(form.getVisibility() == View.GONE ? 0f : 45f).setDuration(200).start();

            setSimulatedDate();

            Toast.makeText(this, "Expense added!", Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Sets up the date editText field.
     * Adds onClickListeners and implements DatePickerDialog
     */
    private void setUpDateField() {
        // No keyboard; tap to pick
        dateField.setFocusable(false);
        dateField.setClickable(true);

        dateField.setOnClickListener(v -> {
            // Get current simulated date
            Calendar calendar = appClock.getCurrentDate();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            // Create the DatePickerDialog
            DatePickerDialog datePicker = new DatePickerDialog(this, (view,
                                                                      selectedYear, selectedMonth,
                                                                      selectedDay) -> {
                // Format the selected date
                selectedDate = Calendar.getInstance();
                selectedDate.set(selectedYear, selectedMonth, selectedDay);

                // Show formatted date in EditText
                dateField.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d",
                        selectedMonth + 1, selectedDay, selectedYear));
            }, year, month, day);

            // Prevent selecting future dates
            datePicker.getDatePicker().setMaxDate(calendar.getTimeInMillis());

            datePicker.show();
        });
    }

    /**
     * Prefills the date field with the current simulated date from AppClock
     */
    private void setSimulatedDate() {
        // Prefill with simulated "today"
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

    @Override
    public void onReminderView(String payload) {
        Intent i = new Intent(this, BudgetActivity.class);
        i.putExtra("openBudgetId", payload);
        startActivity(i);
    }

}
