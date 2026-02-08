package com.example.sprint1;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.sprint1.model.Budget;
import com.example.sprint1.model.BudgetAnalytics;
import com.example.sprint1.model.Expense;


import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class AdiUnitTests {

    private Expense fakeExpense() {
        Expense e = new Expense();
        e.setAmount(25.0);
        e.setDescription("Mock expense for testing");
        e.setExpenseId("dummy123");
        return e;
    }

    private Budget fakeBudget() {
        Budget b = new Budget();
        b.setAmount(100.0);
        b.setSpent(40.0);
        return b;
    }

    @Test
    public void testExpenseCreation() {
        Expense e = fakeExpense();
        assertEquals(25.0, e.getAmount(), 0.01);
        assertTrue(e.getDescription().contains("testing"));
    }

    @Test
    public void testBudgetCalculation() {
        Budget b = fakeBudget();
        assertEquals(60.0, b.getRemaining(), 0.01);
    }

    @Test
    public void testAnalyticsSetup() {
        BudgetAnalytics ba = new BudgetAnalytics("Test Budget", 50.0, 100.0);
        assertEquals("Test Budget", ba.getName());
        assertEquals(50.0, ba.getSpent(), 0.01);
    }

    @Test
    public void testExpenseToString() {
        Expense e = fakeExpense();
        String result = e.toString();
        assertTrue(result.length() > 0);
    }

    @Test
    public void testBudgetReset() {
        Budget b = fakeBudget();
        b.resetAmount();
        assertTrue(b.getAmount() >= 0);
    }

    // Sprint 4 Additional Unit Tests

    @Test
    public void testBudgetNotNegativeRemaining() {
        Budget b = new Budget();
        b.setAmount(200.0);
        b.setSpent(250.0); // overspend scenario
        assertTrue(b.getRemaining() <= 0);
    }

    @Test
    public void testExpenseComparisonLogic() {
        Expense e1 = new Expense();
        e1.setAmount(10.0);

        Expense e2 = new Expense();
        e2.setAmount(20.0);

        assertTrue(e2.getAmount() > e1.getAmount());
    }

    @Test
    public void testBudgetAnalyticsInitialization() {
        BudgetAnalytics ba = new BudgetAnalytics("Test Budget", 50.0, 100.0);
        assertEquals("Test Budget", ba.getName());
    }

    @Test
    public void testExpenseDefaultCategoryStringExists() {
        Expense e = new Expense();
        e.setAmount(15.0);
        e.setDescription("Food expense");

        String result = e.toString();
        assertTrue(result.contains("expense")); // generic check
    }

    @Test
    public void testZeroExpenseListReturnsZeroTotal() {
        List<Expense> expenses = new ArrayList<>();
        double total = 0.0;
        for (Expense e : expenses) {
            total += e.getAmount();
        }
        assertEquals(0.0, total, 0.01);
    }
}
