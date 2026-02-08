package com.example.sprint1;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.text.SimpleDateFormat;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.model.Category;
import com.example.sprint1.model.Budget;
import com.example.sprint1.model.Status;
import com.example.sprint1.view.BudgetAdapter;

public class YashUnitTest {
    private BudgetAdapter adapter;

    @Before
    public void setUp() {
        List<Budget> data = new ArrayList<>();
        adapter = new BudgetAdapter(data);
    }

    /**
     * Verifies that when the budget is null, the method returns the incomplete status color.
     * This ensures the method handles null input correctly and flags missing budget data.
     */
    @Test
    public void testNullBudgetReturnsIncomplete() {
        int color = adapter.getBudgetStatusColor(null, Collections.emptyList());
        assertEquals(Status.INCOMPLETE.color, color);
    }

    /**
     * Verifies that a future-dated budget with no expenses returns the IN_PROGRESS status color.
     * This confirms that the budget is active and awaiting expense entries.
     */
    @Test
    public void testFutureBudgetWithNoExpensesReturnsInProgress() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");

        long futureDate   = sdf.parse("12/31/2099").getTime();  // date field
        long creationTime = System.currentTimeMillis();

        Budget future = new Budget("Future Budget", 100.0,
                Category.RENT, futureDate, creationTime, "test", Frequency.MONTHLY);

        int color = adapter.getBudgetStatusColor(future, java.util.Collections.emptyList());
        assertEquals(Status.IN_PROGRESS.color, color);
    }
}




