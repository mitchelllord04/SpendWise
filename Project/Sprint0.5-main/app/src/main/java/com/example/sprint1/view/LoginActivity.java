package com.example.sprint1.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprint1.R;
import com.example.sprint1.model.Validation;
import com.example.sprint1.viewmodel.LoginViewModel;

public class LoginActivity extends AppCompatActivity {
    private static final String THEME_PREFS = "theme_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String REMINDERS_PREFS = "reminders";
    private static final String KEY_MISSED_EXPENSE = "missed_expense_shown";
    
    private Button loginBtn;
    private Button createAcctBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Bind views to their XML counterparts
        setupViews();

        // Setup login button
        setupLoginBtn();

        // Setup create account button
        setupCreateAccountBtn();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    /**
     * Bind views to their XML counterparts
     */
    private void setupViews() {
        loginBtn = findViewById(R.id.btn_login);
        createAcctBtn = findViewById(R.id.btn_create_account);
    }

    /**
     * Setup onClickListener for login button
     */
    private void setupLoginBtn() {
        loginBtn.setOnClickListener(l -> {
            EditText emailField = findViewById(R.id.email_field);
            EditText passwordField = findViewById(R.id.password_field);

            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString().trim();

            if (!Validation.validEmail(email) && !Validation.validPassword(password)) {
                Toast.makeText(this, "Must enter email and password", Toast.LENGTH_LONG).show();
            } else {
                LoginViewModel viewmodel = new ViewModelProvider(this).get(LoginViewModel.class);

                viewmodel.login(email, password, task -> {
                    if (task.isSuccessful()) {
                        handle();
                    } else {
                        Toast.makeText(
                                this,
                                "Login Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
            }
        });
    }

    /**
     * Setup onClickListener for create account button
     */
    private void setupCreateAccountBtn() {
        createAcctBtn.setOnClickListener(c -> {
            Intent intent = new Intent(LoginActivity.this, CreateAccountActivity.class);
            startActivity(intent);
        });
    }

    private void handle() {
        reset();
        lightMode();
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
        startActivity(intent);
    }

    private void reset() {
        getSharedPreferences(REMINDERS_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_MISSED_EXPENSE, false)
                .apply();
    }

    private void lightMode() {
        getSharedPreferences(THEME_PREFS, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_DARK_MODE, false)
                .apply();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
    }
}
