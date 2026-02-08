package com.example.sprint1.view;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

/**
 * FYIP: adding ReminderActionListener so host Activity can react to the "View" button.
 */
public class ReminderDialogFragment extends DialogFragment {

    private static final String ARG_ID = "arg_id";
    private static final String ARG_TYPE = "arg_type";
    private static final String ARG_TITLE = "arg_title";
    private static final String ARG_MESSAGE = "arg_message";
    private static final String ARG_PAYLOAD = "arg_payload";

    private Runnable onDismissListener = null;

    /**
     * Host activity may implement this to handle "View" action.
     */
    public interface ReminderActionListener {
        /**
         * Called when user taps "View" in the reminder popup.
         * @param payload optional payload (e.g. budgetId)
         */
        void onReminderView(String payload);
    }

    private ReminderActionListener actionListener = null;

    public static ReminderDialogFragment newInstance(String id, String type, String title, String message, String payload) {
        ReminderDialogFragment f = new ReminderDialogFragment();
        Bundle b = new Bundle();
        b.putString(ARG_ID, id);
        b.putString(ARG_TYPE, type);
        b.putString(ARG_TITLE, title);
        b.putString(ARG_MESSAGE, message);
        b.putString(ARG_PAYLOAD, payload);
        f.setArguments(b);
        return f;
    }

    public void setOnDismissListener(Runnable r) {
        this.onDismissListener = r;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof ReminderActionListener) {
            actionListener = (ReminderActionListener) context;
        } else {
            actionListener = null;
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        String title = getArguments() != null ? getArguments().getString(ARG_TITLE) : "Reminder";
        String message = getArguments() != null ? getArguments().getString(ARG_MESSAGE) : "";
        final String payload = getArguments() != null ? getArguments().getString(ARG_PAYLOAD) : null;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(title)
                .setMessage(message)
                .setPositiveButton("View", (dialog, which) -> {
                    // Notify host activity if it implements the listener
                    if (actionListener != null) {
                        actionListener.onReminderView(payload);
                    }
                    dismiss();
                })
                .setNegativeButton("Dismiss", (dialog, which) -> dismiss());

        AlertDialog d = builder.create();
        d.setCanceledOnTouchOutside(true);
        return d;
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (onDismissListener != null) onDismissListener.run();
    }
}
