package com.example.sprint1.model;

import java.util.Calendar;

public class Validation {

    private Validation() {
        // Hide implicit public constructor
    }

    /**
     * Determines if the passed in email is valid
     *
     * Email must be non null
     * Must contain a "@"
     * Must contain a "." (for .com, .net, etc)
     * Must be at least three characters long
     *
     * @param email The email to be checked
     * @return True if valid, false otherwise
     */
    public static boolean validEmail(String email) {
        return email != null  && email.contains("@") && email.contains(".") && email.length() >= 3;
    }

    /**
     * Determines if the given password is valid
     *
     * Password must be a least 6 characters long
     * Must contain at least one letter
     * Must contain at least one digit
     * Must contain at least one special character
     *
     * @param password The password to be checked
     * @return True if valid, false otherwise
     */
    public static boolean validPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        for (Character c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecialChar = true;
            }

            if (hasLetter && hasDigit && hasSpecialChar) {
                return true;
            }
        }

        return false;
    }

    /**
     * Ensures that given expense or budget amount is valid
     *
     * Amount must be non-empty and positive
     *
     * @param amt amount to be checked
     * @return The amount as a double if valid, null if invalid
     */
    public static Double validAmount(String amt) {
        if (amt.isEmpty()) {
            return null;
        }

        double amount = Double.parseDouble(amt);
        if (amount <= 0) {
            return null;
        }

        return amount;
    }

    public static boolean dateIsOnOrAfter(Calendar target, Calendar reference) {
        Calendar t = (Calendar) target.clone();
        Calendar r = (Calendar) reference.clone();

        t.set(Calendar.HOUR_OF_DAY, 0);
        t.set(Calendar.MINUTE, 0);
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);

        r.set(Calendar.HOUR_OF_DAY, 0);
        r.set(Calendar.MINUTE, 0);
        r.set(Calendar.SECOND, 0);
        r.set(Calendar.MILLISECOND, 0);

        return t.getTimeInMillis() >= r.getTimeInMillis();
    }
}
