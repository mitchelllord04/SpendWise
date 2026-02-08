package com.example.sprint1.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprint1.model.Budget;
import com.example.sprint1.model.Category;
import com.example.sprint1.model.Expense;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.viewmodel.LoginViewModel;
import com.example.sprint1.R;

import java.util.Calendar;

public class CreateAccountActivity extends AppCompatActivity {
    private LoginViewModel viewModel;
    private EditText emailField;
    private EditText passwordField;
    private Button registerBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_account);

        initializeViews();
        setupClickListeners();
        setupWindowInsets();
    }

    private void initializeViews() {
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        emailField = findViewById(R.id.email_field_register);
        passwordField = findViewById(R.id.password_field_register);
        registerBtn = findViewById(R.id.btn_register);
    }

    private void setupClickListeners() {
        registerBtn.setOnClickListener(v -> handleRegistration());
    }

    private void handleRegistration() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (!isValidInput(email, password)) {
            showToast("Please enter both email and password");
            return;
        }

        registerBtn.setEnabled(false); // Prevent double-tap

        viewModel.register(email, password, task -> {
            registerBtn.setEnabled(true);

            if (task.isSuccessful()) {
                showToast("Welcome! Account created successfully");
                setupInitialUserData();
                navigateToLogin();
            } else {
                String errorMsg = task.getException() != null
                        ? task.getException().getMessage() : "Registration failed";
                showToast("Error: " + errorMsg);
            }
        });
    }

    private boolean isValidInput(String email, String password) {
        return !TextUtils.isEmpty(email) && !TextUtils.isEmpty(password);
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.create_account), (v,
                                                                                      insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupInitialUserData() {
        Calendar groceryStart = Calendar.getInstance();
        groceryStart.set(Calendar.DAY_OF_MONTH, 1);

        Budget groceryBudget = new Budget(
                "Weekly Groceries",
                400,
                Category.GROCERIES,
                groceryStart.getTimeInMillis(),
                System.currentTimeMillis(),
                "yadyadya",
                Frequency.WEEKLY
        );

        Calendar lastShopping = Calendar.getInstance();
        lastShopping.add(Calendar.DAY_OF_YEAR, -3);

        Expense recentGroceries = new Expense(
                "Grocery run",
                85,
                Category.GROCERIES,
                lastShopping.getTimeInMillis(),
                "Went to Walmart",
                null
        );

        groceryBudget.addExpenseAmount(recentGroceries.getAmount());

        Budget rentBudget = new Budget(
                "Monthly Rent",
                1200,
                Category.RENT,
                groceryStart.getTimeInMillis(),
                System.currentTimeMillis(),
                "rent sucks man",
                Frequency.MONTHLY
        );

        Expense monthlyRent = new Expense(
                "October's Rent",
                1000,
                Category.RENT,
                lastShopping.getTimeInMillis(),
                "Paid October's rent",
                null
        );

        rentBudget.addExpenseAmount(monthlyRent.getAmount());

        FirestoreHelper firestore = FirestoreHelper.getInstance();
        firestore.addBudget(groceryBudget);
        firestore.addExpense(recentGroceries);
        firestore.addBudget(rentBudget);
        firestore.addExpense(monthlyRent);
    }
}