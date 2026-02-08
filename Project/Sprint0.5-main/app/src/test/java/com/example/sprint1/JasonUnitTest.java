package com.example.sprint1;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

import com.example.sprint1.model.Category;
import com.example.sprint1.model.Expense;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.model.Budget;
import com.example.sprint1.model.Reminder;
import com.example.sprint1.model.ChatMessage;
import com.google.firebase.Timestamp;

public class JasonUnitTest {
    private static final String CLOTHES = "Clothes";

    @Test
    //Test to see if the setters and getters for the expense.java class are functioning properly
    public void settersAnsGetter() {
        Expense expense = new Expense();
        double amount = 800.57;
        Category category = Category.OTHER;
        long date = Calendar.getInstance().getTimeInMillis();
        String description = "Clothes with left over expenses.";

        expense.setName(CLOTHES);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDate(date);
        expense.setDescription(description);

        assertEquals(CLOTHES, expense.getName());
        assertEquals(amount, expense.getAmount(), 0.001);
        assertEquals(category, expense.getCategory());
        assertEquals(date, expense.getDate());
        assertEquals(description, expense.getDescription());
    }

    //Test to check that the toString() method in expense correctly works
    @Test
    public void stringInField() {
        Expense expense = new Expense();
        expense.setName("clothes");
        expense.setAmount(800.57);
        expense.setCategory(Category.OTHER);
        expense.setDate(System.currentTimeMillis());
        expense.setDescription("Other");
        expense.setGroupId("GroupA");

        String result = expense.toString();

        assertTrue(result.contains("clothes"));
        assertTrue(result.contains("800.57"));
        assertTrue(result.contains("Other"));
    }

    @Test
    //Test to check if the budget progress is being calculated correctly for the calculator requirement
    public void budgetProgressCalculation() {
        Budget budget = new Budget("Food", 100, Category.GROCERIES, System.currentTimeMillis(), System.currentTimeMillis(), "Food spent", Frequency.MONTHLY);
        budget.addExpenseAmount(50);
        double progress = budget.getProgress();
        assertEquals(.5, progress, 0.001);
    }

    @Test
    //Test to check if the budget progress is decreasing correctly
    public void budgetProgressDecreasing() {
        Budget budget = new Budget("Food", 100, Category.GROCERIES, System.currentTimeMillis(), System.currentTimeMillis(), "Food spent", Frequency.MONTHLY);
        budget.addExpenseAmount(50);
        double remaining = budget.getRemaining();
        assertEquals(50, remaining, 0.001);
    }

    //Sprint 4 Unit Tests

    @Test
    public void reminderCorrectFields() {
        Reminder reminder = new Reminder("12", Reminder.Type.BUDGET_THRESHOLD, "warning", "reached limit", "groceries");
        assertEquals("12", reminder.getId());
        assertEquals(Reminder.Type.BUDGET_THRESHOLD, reminder.getType());
        assertEquals("warning", reminder.getTitle());
        assertEquals("groceries", reminder.getPayload());
    }


    @Test
    public void chatFields() {
        ChatMessage msg = new ChatMessage("hey", true);
        assertEquals("hey", msg.getText());
        assertTrue(msg.isUser);
        assertFalse(msg.isTyping());
        assertNotNull(msg.getTimestamp());
    }
}
