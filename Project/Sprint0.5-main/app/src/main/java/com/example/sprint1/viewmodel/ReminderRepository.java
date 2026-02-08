package com.example.sprint1.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.sprint1.model.AppClockImpl;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Reminder;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.*;

public class ReminderRepository {

    private final FirestoreHelper helper = FirestoreHelper.getInstance();
    private final double budgetThreshold = 0.85;

    public LiveData<Reminder> observeMissedExpenseReminder() {
        MutableLiveData<Reminder> out = new MutableLiveData<>();
        String uid = helper.getUid();
        if (uid == null) {
            return out;
        }

        helper.listenLatestExpense(uid, new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(QuerySnapshot snapshots, FirebaseFirestoreException e) {
                if (e != null) {
                    return;
                }

                long now = AppClockImpl
                        .getInstance(FirestoreHelper.getInstance().getAppContext())
                        .getCurrentDate()
                        .getTimeInMillis();
                long daysSince;

                if (snapshots == null || snapshots.isEmpty()) {
                    daysSince = Long.MAX_VALUE;
                } else {
                    Long date = snapshots.getDocuments().get(0).getLong("date");
                    daysSince = date == null ? Long.MAX_VALUE :
                            (now - date) / (1000L * 60 * 60 * 24);
                }

                if (daysSince >= 3) {
                    String msg = daysSince == Long.MAX_VALUE
                            ? "You haven't logged any expense yet. Start tracking!"
                            : "It's been " + daysSince + " day(s) since your last expense.";
                    Reminder r = new Reminder(UUID.randomUUID().toString(),
                            Reminder.Type.MISSED_EXPENSE_LOG,
                            "Missed expense logs",
                            msg, null);
                    out.setValue(r);
                } else {
                    out.setValue(null);
                }
            }
        });

        return out;
    }
}