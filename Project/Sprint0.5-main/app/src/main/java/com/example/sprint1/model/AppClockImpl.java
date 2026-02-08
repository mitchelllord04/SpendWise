package com.example.sprint1.model;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;

public class AppClockImpl {
    private static final String PREF_NAME = "app_clock_prefs";
    private static final String KEY_DATE = "selected_date";
    private static AppClockImpl instance;
    private final SharedPreferences prefs;

    private AppClockImpl(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static AppClockImpl getInstance(Context context) {
        if (instance == null) {
            instance = new AppClockImpl(context.getApplicationContext());
        }
        return instance;
    }

    public Calendar getCurrentDate() {
        long stored = prefs.getLong(KEY_DATE, Long.MIN_VALUE);
        Calendar calendar = Calendar.getInstance();
        if (stored != Long.MIN_VALUE) {
            calendar.setTimeInMillis(stored);
        }
        return calendar;
    }

    public void setCurrentDate(Calendar date) {
        prefs.edit().putLong(KEY_DATE, date.getTimeInMillis()).apply();
    }

    public void resetToToday() {
        prefs.edit().remove(KEY_DATE).apply();
    }

    public boolean isOverridden() {
        return prefs.contains(KEY_DATE);
    }
}
