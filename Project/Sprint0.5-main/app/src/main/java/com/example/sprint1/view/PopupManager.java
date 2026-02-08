// com.example.sprint1.util.PopupManager.java
package com.example.sprint1.view;

import android.os.Handler;
import android.os.Looper;

import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;

import com.example.sprint1.model.Reminder;
import com.example.sprint1.view.ReminderDialogFragment;

import java.util.LinkedList;
import java.util.Queue;
import java.util.UUID;

public class PopupManager {
    private static PopupManager instance;
    private final Queue<Reminder> queue = new LinkedList<>();
    private boolean showing = false;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private PopupManager() {}

    public static synchronized PopupManager getInstance() {
        if (instance == null) instance = new PopupManager();
        return instance;
    }

    /** Enqueue a reminder. If nothing showing, will present immediately. */
    public void enqueue(FragmentActivity activity, Reminder reminder) {
        if (reminder == null || activity == null) return;
        mainHandler.post(() -> {
            queue.add(reminder);
            presentNext(activity);
        });
    }

    private void presentNext(FragmentActivity activity) {
        if (showing) {
            return;
        }

        Reminder next = queue.poll();
        if (next == null) {
            return;
        }

        showing = true;
        showDialog(activity, next);
    }

    private void showDialog(FragmentActivity activity, Reminder reminder) {
        FragmentManager fm = activity.getSupportFragmentManager();
        // Remove any existing old tag
        ReminderDialogFragment dialog = ReminderDialogFragment.newInstance(
                reminder.getId(),
                reminder.getType().name(),
                reminder.getTitle(),
                reminder.getMessage(),
                reminder.getPayload()
        );
        // callback when dismissed -> set showing=false and present next
        dialog.setOnDismissListener(() -> {
            showing = false;
            mainHandler.post(() -> presentNext(activity));
        });

        dialog.show(fm, "reminder_" + reminder.getId());
    }

    /** Convenience factory for reminders without external id */
    public Reminder makeReminder(Reminder.Type type, String title, String message, String payload) {
        return new Reminder(UUID.randomUUID().toString(), type, title, message, payload);
    }

    public void clearAll() {
        queue.clear();
    }
}

