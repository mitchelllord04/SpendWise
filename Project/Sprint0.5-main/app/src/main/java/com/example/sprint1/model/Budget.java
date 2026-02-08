package com.example.sprint1.model;

/**
 * User budget object.
 * Used to create budgets that are added to Firestore.
 * Inherits from FinanceItem superclass.
 */
public class Budget extends FinanceItem {
    private String budgetId;
    private double amount;
    private double originalAmount;
    private double spent;
    private long creationTime;
    private long lastResetDate;
    private Frequency frequency;

    public Budget() {
        super();
        this.originalAmount = 0.0;
        this.lastResetDate = System.currentTimeMillis();
    }

    public Budget(String name,
                  double amount,
                  Category category,
                  long date,
                  long creationTime,
                  String description,
                  Frequency frequency) {
        super(name, category, date, description);
        this.amount = amount;
        this.originalAmount = amount;
        this.spent = 0;
        this.creationTime = creationTime;
        this.lastResetDate = date;
        this.frequency = frequency;
    }

    public String getBudgetId() {
        return budgetId;
    }

    public void setBudgetId(String budgetId) {
        this.budgetId = budgetId;
    }

    @Override
    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getSpent() {
        return spent;
    }

    public void setSpent(double amount) {
        this.spent = amount;
    }

    public void addExpenseAmount(double amount) {
        spent += amount;
    }

    public void subtractExpenseAmount(double amount) {
        spent -= amount;
    }

    public double getProgress() {
        if (amount == 0) {
            return 0;
        }
        return spent / amount;
    }

    public double getRemaining() {
        return amount - spent;
    }

    public long getCreationTime() {
        return creationTime;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public double getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(double originalAmount) {
        this.originalAmount = originalAmount;
    }

    public long getLastResetDate() {
        return lastResetDate;
    }

    public void setLastResetDate(long lastResetDate) {
        this.lastResetDate = lastResetDate;
    }

    public void resetAmount() {
        if (this.originalAmount == 0.0 && this.amount > 0) {
            this.originalAmount = this.amount;
        }
        this.amount = this.originalAmount;
        this.lastResetDate = System.currentTimeMillis();
    }
}