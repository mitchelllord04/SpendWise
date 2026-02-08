package com.example.sprint1.model;

import com.google.firebase.auth.FirebaseAuth;

/**
 * User expense object.
 * Used to create expenses that are added to Firestore.
 * Inherits from FinanceItem superclass.
 */
public class Expense extends FinanceItem {
    private String expenseId;
    private double amount;
    private String groupId;
    private String userEmail;

    public Expense() {
        super();
    }

    public Expense(String name,
                   double amount,
                   Category category,
                   long date,
                   String description,
                   String groupId) {
        super(name, category, date, description);
        this.amount = amount;
        this.groupId = groupId;
        this.userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
    }

    public String getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(String expenseId) {
        this.expenseId = expenseId;
    }

    @Override
    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    @Override
    public String toString() {
        return String.format(
                "Expense name: %s%nExpense amount: %.2f%n"
                        + "Expense category: %s%nExpense date: %s%nExpense description: %s%n",
                getName(),
                amount,
                getCategory(),
                getDateAsCalendar().getTime().toString(),
                getDescription()
        );
    }
}