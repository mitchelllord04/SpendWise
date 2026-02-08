package com.example.sprint1.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprint1.R;
import com.example.sprint1.model.AppClockImpl;
import com.example.sprint1.model.Invitation;
import com.example.sprint1.model.InvitationStatus;
import com.example.sprint1.model.Membership;
import com.example.sprint1.viewmodel.GroupViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class GroupDetailsFragment extends Fragment {

    private LinearLayout membersContainer;
    private GroupViewModel viewModel;
    private String groupId;
    private TextView tvStatus;

    private Long currentPeriodStart = null;
    private Long currentPeriodEnd = null;

    private TextView tvProgressSummary, tvDaysRemaining, tvCreationDate, tvPeriod;
    private ProgressBar groupProgressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_group_details, container, false);

        TextView tvGroupName = view.findViewById(R.id.tvGroupNameDetail);
        TextView tvCreatorEmail = view.findViewById(R.id.tvCreatorEmailDetail);
        TextView tvChallengeTitle = view.findViewById(R.id.tvChallengeTitleDetail);
        TextView tvGoalAmount = view.findViewById(R.id.tvGoalAmountDetail);
        TextView tvFrequency = view.findViewById(R.id.tvFrequencyDetail);
        TextView tvNotes = view.findViewById(R.id.tvNotesDetail);

        tvStatus = view.findViewById(R.id.tvGroupStatus);
        membersContainer = view.findViewById(R.id.membersContainer);
        tvProgressSummary = view.findViewById(R.id.tvProgressSummary);
        tvDaysRemaining = view.findViewById(R.id.tvDaysRemaining);
        tvCreationDate = view.findViewById(R.id.tvCreationDate);
        tvPeriod = view.findViewById(R.id.tvPeriod);
        groupProgressBar = view.findViewById(R.id.groupProgressBar);

        Button backBtn = view.findViewById(R.id.btnBackGroupDetails);
        backBtn.setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        viewModel = new ViewModelProvider(requireActivity()).get(GroupViewModel.class);

        if (getArguments() != null) {
            groupId = getArguments().getString("groupId");
            String creatorEmail = getArguments().getString("creatorEmail");
            double goalAmount = getArguments().getDouble("goalAmount");

            tvGroupName.setText(getArguments().getString("name"));
            tvCreatorEmail.setText("Creator: " + creatorEmail);
            tvChallengeTitle.setText("Challenge: " + getArguments().getString("challengeTitle"));
            tvGoalAmount.setText(String.format(Locale.getDefault(), "Goal Amount: $%.2f", goalAmount));

            tvFrequency.setText("Frequency: " + getArguments().getString("frequency"));
            tvNotes.setText("Notes: " + getArguments().getString("notes"));

            setupInviteButton(view, creatorEmail);
            setupDeleteButton(view, creatorEmail);
        }

        observeContribution();
        loadMembers();

        return view;
    }

    private void observeContribution() {
        viewModel.getPeriodContribution().observe(getViewLifecycleOwner(), total -> {
            updateGroupProgress(total, getArguments().getDouble("goalAmount"), currentPeriodStart, currentPeriodEnd);
        });
    }

    private void setupInviteButton(View view, String creatorEmail) {
        Button sendInviteButton = view.findViewById(R.id.btn_send_invite);
        EditText receiverEmailInput = view.findViewById(R.id.et_receiver_email);

        String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        if (!currentUserEmail.equals(creatorEmail)) {
            sendInviteButton.setVisibility(View.GONE);
            receiverEmailInput.setVisibility(View.GONE);
            return;
        }

        sendInviteButton.setOnClickListener(v -> {
            String receiverEmail = receiverEmailInput.getText().toString().trim();
            if (receiverEmail.isEmpty()) return;

            Invitation invitation = new Invitation(null, groupId, currentUserEmail, receiverEmail, InvitationStatus.PENDING);

            viewModel.sendInvitation(invitation,
                    aVoid -> Toast.makeText(requireContext(), "Invitation sent!", Toast.LENGTH_SHORT).show(),
                    e -> {
                        if (e.getMessage().equals("DuplicateInvitation")) {
                            Toast.makeText(requireContext(), "Already invited.", Toast.LENGTH_SHORT).show();
                        } else if (e.getMessage().equals("AlreadyMember")) {
                            Toast.makeText(requireContext(), "User already in group.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireContext(), "Failed to send invite.", Toast.LENGTH_SHORT).show();
                        }
                    }
            );

            receiverEmailInput.setText("");
        });
    }

    private void setupDeleteButton(View view, String creatorEmail) {
        Button deleteBtn = view.findViewById(R.id.btn_delete_group);

        String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        if (!currentUserEmail.equals(creatorEmail)) {
            deleteBtn.setVisibility(View.GONE);
            return;
        }

        deleteBtn.setOnClickListener(d -> {
            if (groupId == null) return;

            viewModel.deleteGroup(
                    groupId,
                    () -> {
                        Toast.makeText(requireContext(), "Group deleted", Toast.LENGTH_SHORT).show();
                        requireActivity().getSupportFragmentManager().popBackStack();
                    },
                    (e) -> Toast.makeText(requireContext(), "Failed to delete group", Toast.LENGTH_SHORT).show()
            );
        });
    }

    private void loadMembers() {
        if (!isAdded()) return;

        viewModel.getGroup(groupId, group -> {
            if (!isAdded()) return;

            tvCreationDate.setText("Date Created: " +
                    new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(group.getDateCreated()));

            if (group.getStatus() != null) {
                tvStatus.setText("Status: " + group.getStatus().getDisplayName());
            }

            viewModel.loadMembersForGroup(groupId, memberships -> {
                if (!isAdded()) return;

                long now = AppClockImpl.getInstance(requireContext()).getCurrentDate().getTimeInMillis();

                currentPeriodStart = null;
                currentPeriodEnd   = null;

                for (Membership m : memberships) {
                    Long start = m.getStartDate();
                    Long end   = m.getEndDate();

                    if (start == null || end == null) continue;

                    if (start <= now && now <= end) {
                        currentPeriodStart = start;
                        currentPeriodEnd = end;
                        break;
                    }
                }

                if (currentPeriodStart == null || currentPeriodEnd == null) {
                    tvPeriod.setText("Current Period: N/A");
                    membersContainer.removeAllViews();
                    memberships.forEach(mem -> addMemberToUI(mem, 0));
                    return;
                }

                tvPeriod.setText(String.format(
                        "Current Period: %s - %s",
                        new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(new java.util.Date(currentPeriodStart)),
                        new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(new java.util.Date(currentPeriodEnd))
                ));

                viewModel.loadGroupContributionsForPeriod(groupId, currentPeriodStart, currentPeriodEnd);

                // refresh members after contributions update
                viewModel.getPeriodContribution().observe(getViewLifecycleOwner(), total -> {
                    membersContainer.removeAllViews();
                    memberships.forEach(mem -> {
                        double amount = viewModel.getContributionForMember(mem.getUserEmail());
                        addMemberToUI(mem, amount);
                    });
                });
            });
        });
    }

    private void addMemberToUI(Membership m, double amount) {
        if (!isAdded()) return;

        TextView tvMember = new TextView(requireContext());
        tvMember.setText("• " + m.getUserEmail() + " | $" + amount + " | " + m.getStatus());
        membersContainer.addView(tvMember);
    }

    private void updateGroupProgress(double total, double goalAmount, Long startDate, Long endDate) {

        groupProgressBar.setProgress((int) Math.min((total / goalAmount) * 100, 100));
        tvProgressSummary.setText(String.format(Locale.getDefault(), "Progress: $%.2f / $%.2f", total, goalAmount));

        if (startDate == null || endDate == null) {
            tvDaysRemaining.setText("Days remaining: N/A");
            return;
        }

        long now = AppClockImpl.getInstance(requireContext()).getCurrentDate().getTimeInMillis();
        if (now < startDate) now = startDate;

        tvDaysRemaining.setText("Days remaining: " + calculateDaysRemaining(endDate, now));
    }

    private int calculateDaysRemaining(long endMillis, long nowMillis) {
        long day = 24L * 60 * 60 * 1000;
        return (int) Math.max(0, Math.ceil((endMillis - nowMillis) / (double) day));
    }
}