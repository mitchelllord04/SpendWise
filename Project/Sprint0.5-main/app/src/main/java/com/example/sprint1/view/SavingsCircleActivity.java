package com.example.sprint1.view;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.sprint1.R;

public class SavingsCircleActivity extends FinanceActivity {
    private ImageButton dashboardButton;
    private ImageButton expenseLogButton;
    private ImageButton budgetButton;
    private ImageButton savingsCircleButton;
    private ImageButton chatbotButton;
    private ImageButton profileButton;

    private boolean isFormVisible = false; // Track form visibility

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_savings_circle);

        // Bind views
        setupViews();

        Button invitationButton = findViewById(R.id.btn_view_invitations);
        invitationButton.setOnClickListener(v -> {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.savingsCircleContainer);

            // If invitations screen is up, close it
            if (currentFragment instanceof InvitationFragment) {
                getSupportFragmentManager().popBackStack();
                invitationButton.setText("View Invitations");
                return;
            }

            // Otherwise open Invitations screen
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.savingsCircleContainer, new InvitationFragment())
                    .addToBackStack("INVITES_SCREEN")
                    .commit();
            invitationButton.setText("Back");
        });


        // Initialize bottom nav bar
        setupBottomNavBar(
                savingsCircleButton,
                dashboardButton,
                expenseLogButton,
                budgetButton,
                savingsCircleButton,
                chatbotButton,
                profileButton
        );

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.savingsCircleContainer, new GroupListFragment())
                .commit();

        Button fabAddGroup = findViewById(R.id.fab_add_group);

        FragmentManager fragmentManager = getSupportFragmentManager();

        fabAddGroup.setOnClickListener(v -> {
            if (!isFormVisible) {
                fragmentManager.beginTransaction()
                        .replace(R.id.savingsCircleContainer, new CreateGroupFragment())
                        .addToBackStack("CreateGroupForm")
                        .commit();
                isFormVisible = true;

            } else {
                fragmentManager.popBackStack("CreateGroupForm", FragmentManager.POP_BACK_STACK_INCLUSIVE);
                isFormVisible = false;
            }
        });


        // Handle when user presses system back button
        fragmentManager.addOnBackStackChangedListener(() -> {
            Fragment currentFragment = fragmentManager.findFragmentById(R.id.savingsCircleContainer);
            isFormVisible = currentFragment instanceof CreateGroupFragment;
            fabAddGroup.animate().rotation(isFormVisible ? 45f : 0f).setDuration(200).start();
        });

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.savings_circle), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);
                    return insets;
                });
    }

    private void setupViews() {
        dashboardButton = findViewById(R.id.nav_dashboard);
        expenseLogButton = findViewById(R.id.nav_expense_log);
        budgetButton = findViewById(R.id.nav_budget);
        savingsCircleButton = findViewById(R.id.nav_savings_circle);
        chatbotButton = findViewById(R.id.nav_chatbot);
        profileButton = findViewById(R.id.nav_profile);
    }
}
