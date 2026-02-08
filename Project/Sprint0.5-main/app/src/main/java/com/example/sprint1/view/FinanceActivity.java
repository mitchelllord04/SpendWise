package com.example.sprint1.view;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * Abstract class representing a screen in SpendWise.
 *
 * Implements the bottom nav bar for each screen.
 */
public abstract class FinanceActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "theme_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyTheme();
        super.onCreate(savedInstanceState);
    }

    private void applyTheme() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    /**
     * Sets up the bottom navigation bar shared across activities.
     *
     * @param selectedButton the button for the current screen
     * @param dashboardButton button that opens DashboardActivity
     * @param expenseLogButton button that opens ExpenseLogActivity
     * @param budgetButton button that opens BudgetActivity
     * @param savingsCircleButton button that opens SavingsCircleActivity
     * @param chatbotButton button that opens ChatbotActivity
     * @param profileButton button that opens UserProfileActivity
     */
    protected void setupBottomNavBar(ImageButton selectedButton,
                                     ImageButton dashboardButton,
                                     ImageButton expenseLogButton,
                                     ImageButton budgetButton,
                                     ImageButton savingsCircleButton,
                                     ImageButton chatbotButton,
                                     ImageButton profileButton) {
        selectedButton.setSelected(true);

        dashboardButton.setOnClickListener(d -> {
            if (selectedButton != dashboardButton) {
                selectedButton.setSelected(false);
                startActivity(new Intent(this, DashboardActivity.class));
                finish();
            }
        });

        expenseLogButton.setOnClickListener(e -> {
            if (selectedButton != expenseLogButton) {
                selectedButton.setSelected(false);
                startActivity(new Intent(this, ExpenseLogActivity.class));
                finish();
            }
        });

        budgetButton.setOnClickListener(b -> {
            if (selectedButton != budgetButton) {
                selectedButton.setSelected(false);
                startActivity(new Intent(this, BudgetActivity.class));
                finish();
            }
        });

        savingsCircleButton.setOnClickListener(s -> {
            if (selectedButton != savingsCircleButton) {
                selectedButton.setSelected(false);
                startActivity(new Intent(this, SavingsCircleActivity.class));
                finish();
            }
        });

        chatbotButton.setOnClickListener(c -> {
            if (selectedButton != chatbotButton) {
                selectedButton.setSelected(false);
                startActivity(new Intent(this, ChatbotActivity.class));
                finish();
            }
        });

        profileButton.setOnClickListener(p -> {
            if (selectedButton != profileButton) {
                selectedButton.setSelected(false);
                startActivity(new Intent(this, UserProfileActivity.class));
                finish();
            }
        });
    }
}
