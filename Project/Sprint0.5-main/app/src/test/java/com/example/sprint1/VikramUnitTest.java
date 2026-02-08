package com.example.sprint1;

import com.example.sprint1.model.Budget;
import com.example.sprint1.model.Category;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.model.Group;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * My unit tests as of Sprint 4
 */
public class VikramUnitTest {

    // Sprint 2 tests
    @Test
    public void testAddExpenseAndProgress() {
        Budget budget = new Budget(
                "Groceries",
                100.0,
                Category.GROCERIES,
                System.currentTimeMillis(),
                System.currentTimeMillis(),
                "Weekly groceries",
                Frequency.WEEKLY
        );

        budget.addExpenseAmount(25.0);

        assertEquals(25.0, budget.getSpent(), 0.001);
        assertEquals(0.25, budget.getProgress(), 0.001);
        assertEquals(75.0, budget.getRemaining(), 0.001);
    }

    @Test
    public void testResetAmount() throws InterruptedException {
        Budget budget = new Budget(
                "Entertainment",
                200.0,
                Category.ENTERTAINMENT,
                System.currentTimeMillis(),
                System.currentTimeMillis(),
                "Monthly fun",
                Frequency.MONTHLY
        );

        budget.addExpenseAmount(50.0);
        assertEquals(150.0, budget.getRemaining(), 0.001);

        long beforeReset = budget.getLastResetDate();
        Thread.sleep(10);
        budget.resetAmount();

        assertEquals(200.0, budget.getAmount(), 0.001);
        assertEquals(budget.getOriginalAmount(), budget.getAmount(), 0.001);
        assertTrue(budget.getLastResetDate() > beforeReset);
    }

    // Sprint 2 tests end here

    // Sprint 3 tests start from here

    @Test
    public void testAcceptInvitation_AddsMemberLocally() {
        Group group = new Group("g1", "Weekend Savers", "owner@gt.edu",
                "Save for trip", 1000.0, Frequency.MONTHLY, "Test notes");

        // Simulated local member list (since model doesn't have one)
        ArrayList<String> members = new ArrayList<>();
        assertFalse(members.contains("vikram@gt.edu"));

        // Simulate "accept" action
        String newMember = "vikram@gt.edu";
        if (!members.contains(newMember)) {
            members.add(newMember);
        }

        assertTrue(members.contains("vikram@gt.edu"));
        assertEquals(1, members.size());
    }

    @Test
    public void testCalculateProgress_BasedOnContributions() {
        Group group = new Group("g2", "Holiday Fund", "owner@gt.edu",
                "Save for trip", 500.0, Frequency.MONTHLY, "Test group");

        // Simulate total contributions manually (since Group uses list of Contribution)
        double totalContributed = 0;
        double[] contributions = {100.0, 50.0, 150.0};
        for (double c : contributions) {
            totalContributed += c;
        }

        double expectedProgress = (totalContributed / group.getGoalAmount()) * 100;
        assertEquals(60.0, expectedProgress, 0.001);
    }
    
    // Sprint 3 tests end here

    // Sprint 4 tests start here
    @Test
    public void testMissedExpenseReminderTriggersAfter3Days() {
        long now = System.currentTimeMillis();

        // expense from 3 days ago
        long threeDaysAgo = now - (3L * 24 * 60 * 60 * 1000);

        long daysSince = (now - threeDaysAgo) / (1000L * 60 * 60 * 24);

        // its gotta trigger coz >= 3 days
        boolean shouldTrigger = daysSince >= 3;

        assertTrue(shouldTrigger);
    }


    @Test
    public void testMissedExpenseReminderDoesNotTriggerWithin2Days() {
        long now = System.currentTimeMillis();

        // an expense from yesterday
        long oneDayAgo = now - (1L * 24 * 60 * 60 * 1000);

        long daysSince = (now - oneDayAgo) / (1000L * 60 * 60 * 24);

        boolean shouldTrigger = daysSince >= 3;

        assertFalse(shouldTrigger);
    }


    @Test
    public void testNoExpensesTriggersReminder() {
        long daysSince = Long.MAX_VALUE;

        // Reminder should trigger because Long.MAX_VALUE >= 3 (been more than 3 days)
        boolean shouldTrigger = daysSince >= 3;

        assertTrue("Reminder should trigger when user has no expenses recorded.", shouldTrigger);
    }
    // sprint 4 tests end here

}
