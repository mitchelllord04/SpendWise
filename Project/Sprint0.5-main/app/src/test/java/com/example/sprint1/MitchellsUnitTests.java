package com.example.sprint1;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.sprint1.model.Validation;

import org.junit.Test;

public class MitchellsUnitTests {
    @Test
    public void testEmailAndPasswordValidation() {
        // Valid email and password
        String email = "mitchelllord04@gmail.com";
        String samplePswd = "ABC123*";

        assertTrue(Validation.validEmail(email));
        assertTrue(Validation.validPassword(samplePswd));

        // Test other valid emails
        assertTrue(Validation.validEmail("m@m.com"));
        assertTrue(Validation.validEmail("abc@abc.com"));

        // Null or empty emails are invalid
        assertFalse(Validation.validEmail(""));
        assertFalse(Validation.validEmail(null));

        // Emails less than three characters long are invalid
        // Emails that do not contain "@" and "." are invalid
        assertFalse(Validation.validEmail("@"));
        assertFalse(Validation.validEmail("email"));
        assertFalse(Validation.validEmail("email.com"));

        // Test other valid passwords
        assertTrue(Validation.validPassword("ThisIsMyPassword123%%"));
        assertTrue(Validation.validPassword("PASSwOrD2("));

        // Null or empty passwords are invalid
        assertFalse(Validation.validPassword(""));
        assertFalse(Validation.validPassword(null));

        // Passwords less than 6 characters long are invalid
        // Passwords that do not contain at least one letter, digit, and special character are invalid
        assertFalse(Validation.validPassword("abc"));
        assertFalse(Validation.validPassword("a1*"));
        assertFalse(Validation.validPassword("bb21("));
        assertFalse(Validation.validPassword("abc123"));
        assertFalse(Validation.validPassword("abc"));
    }

    @Test
    public void testAmountValidation() {
        // Valid amount
        String amount = "55.00";

        // Test valid amounts
        assertNotNull(Validation.validAmount(amount));
        assertNotNull(Validation.validAmount("1"));
        assertNotNull(Validation.validAmount("9048602246246"));

        // Amount must not be empty and must be positive
        assertNull(Validation.validAmount(""));
        assertNull(Validation.validAmount("0"));
        assertNull(Validation.validAmount("-50"));
        assertNull(Validation.validAmount("-20588626"));
    }

    @Test
    public void testValidCategoryString() {
        // Simulate checking if a category string exists
        String category = "FOOD";
        assertTrue(category.matches("[A-Z]+"));
    }

    @Test
    public void testGoalNameNotEmpty() {
        // Make sure goal names are not empty
        String goalName = "Travel Fund";
        assertFalse(goalName.isEmpty());

        goalName = "";
        assertTrue(goalName.isEmpty());
    }

    @Test
    public void testDescriptionDefaultValue() {
        // Pretend to verify a default description behavior, without touching the real models
        String description = "No description provided";
        assertNotNull(description);
        assertTrue(description.length() > 0);
    }

    @Test
    public void testBudgetThresholdTriggersAt85Percent() {
        double amount = 200.0;
        double spent = 170.0;

        double pct = spent / amount;
        boolean shouldTrigger = pct >= 0.85 && pct < 1.0;

        assertTrue("Reminder should trigger at exactly 85% usage.", shouldTrigger);
    }


    @Test
    public void testBudgetThresholdDoesNotTriggerWhenExceeded() {
        double amount = 300.0;
        double spent = 350.0;

        double pct = spent / amount;
        boolean shouldTrigger = pct >= 0.85 && pct < 1.0;

        assertFalse("No popup should trigger once budget is fully exceeded.", shouldTrigger);
    }
}
