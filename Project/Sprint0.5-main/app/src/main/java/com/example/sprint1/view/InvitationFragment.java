package com.example.sprint1.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.R;
import com.example.sprint1.model.Invitation;
import com.example.sprint1.viewmodel.GroupViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class InvitationFragment extends Fragment {

    private GroupViewModel viewModel;
    private InvitationAdapter adapter;
    private RecyclerView recyclerView;
    private String currentUserEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable android.view.ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_invitations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();

        viewModel = new ViewModelProvider(requireActivity()).get(GroupViewModel.class);

        recyclerView = view.findViewById(R.id.invitationsRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new InvitationAdapter(new ArrayList<>(), viewModel, currentUserEmail);
        recyclerView.setAdapter(adapter);

        viewModel.getInvitationsLiveData().observe(
                getViewLifecycleOwner(),
                this::updateAdapterData
        );

        viewModel.loadInvitations(currentUserEmail);
    }

    private void updateAdapterData(List<Invitation> invites) {
        adapter.updateData(invites);

        if (invites.isEmpty()) {
            Toast.makeText(requireContext(), "No invitations available", Toast.LENGTH_SHORT).show();
        }
    }
}