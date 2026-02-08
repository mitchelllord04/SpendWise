package com.example.sprint1.view;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprint1.R;
import com.example.sprint1.model.Frequency;
import com.example.sprint1.model.Group;
import com.example.sprint1.viewmodel.GroupViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class CreateGroupFragment extends Fragment {

    private EditText etGroupName;
    private EditText etChallengeTitle;
    private EditText etGoalAmount;
    private EditText etNotes;
    private Spinner spinnerFrequency;
    private Button btnCreateGroup;
    private GroupViewModel groupViewModel;
    private String currentGroupId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create_group, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        etGroupName = view.findViewById(R.id.etGroupName);
        etChallengeTitle = view.findViewById(R.id.etChallengeTitle);
        etGoalAmount = view.findViewById(R.id.etGoalAmount);
        etNotes = view.findViewById(R.id.etNotes);
        spinnerFrequency = view.findViewById(R.id.spinnerFrequency);
        btnCreateGroup = view.findViewById(R.id.btnCreateGroup);

        groupViewModel = new ViewModelProvider(requireActivity()).get(GroupViewModel.class);

        // Frequency dropdown options
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.frequency_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(adapter);

        btnCreateGroup.setOnClickListener(v -> createGroup());
    }

    private void createGroup() {
        String name = etGroupName.getText().toString().trim();
        String challenge = etChallengeTitle.getText().toString().trim();
        String goalText = etGoalAmount.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        String frequencyText = spinnerFrequency.getSelectedItem().toString();

        Frequency frequency = null;
        for (Frequency f : Frequency.values()) {
            if (f.toString().equals(frequencyText)) {
                frequency = f;
                break;
            }
        }

        if (frequency == null) {
            Toast.makeText(getContext(), "Invalid frequency selected", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(name)
                || TextUtils.isEmpty(challenge)
                || TextUtils.isEmpty(goalText)) {
            Toast.makeText(
                    getContext(), "Please fill all required fields", Toast.LENGTH_SHORT
            ).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        double goal;
        try {
            goal = Double.parseDouble(goalText);
        } catch (NumberFormatException e) {
            Toast.makeText(
                    getContext(),
                    "Please enter a valid number for goal amount",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Group group = new Group(
                null,
                name,
                user.getEmail(),
                challenge,
                goal,
                frequency,
                notes
        );

        groupViewModel.createGroup(
                group,
                groupId -> {
                    if (getContext() == null || !isAdded()) {
                        return;
                    }
                    currentGroupId = groupId;
                    Toast.makeText(getContext(), "Group created!", Toast.LENGTH_SHORT).show();
                    clearFields();
                },
                e -> {
                    if (getContext() == null || !isAdded()) {
                        return;
                    }
                    Toast.makeText(getContext(), "Error creating group", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void clearFields() {
        etGroupName.setText("");
        etChallengeTitle.setText("");
        etGoalAmount.setText("");
        etNotes.setText("");
        spinnerFrequency.setSelection(0);
    }
}
