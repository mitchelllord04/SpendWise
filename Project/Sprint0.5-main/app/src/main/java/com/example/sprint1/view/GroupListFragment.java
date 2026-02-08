package com.example.sprint1.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.R;
import com.example.sprint1.model.Group;
import com.example.sprint1.viewmodel.GroupViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class GroupListFragment extends Fragment {

    private RecyclerView rvGroups;
    private TextView tvNoGroups;
    private GroupAdapter adapter;
    private GroupViewModel viewModel;
    private final List<Group> groupList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_group_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        rvGroups = view.findViewById(R.id.rvGroups);
        tvNoGroups = view.findViewById(R.id.tvNoGroups);

        rvGroups.setLayoutManager(new LinearLayoutManager(requireContext()));

        viewModel = new ViewModelProvider(requireActivity()).get(GroupViewModel.class);

        adapter = new GroupAdapter(groupList, group -> {
            GroupDetailsFragment fragment = new GroupDetailsFragment();

            Bundle bundle = new Bundle();
            bundle.putString("groupId", group.getId());
            bundle.putString("name", group.getName());
            bundle.putString("creatorEmail", group.getCreatorEmail());
            bundle.putString("challengeTitle", group.getChallengeTitle());
            bundle.putDouble("goalAmount", group.getGoalAmount());
            bundle.putString("frequency", group.getFrequency().toString());
            bundle.putString("notes", group.getNotes());
            fragment.setArguments(bundle);

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.savingsCircleContainer, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        rvGroups.setAdapter(adapter);

        observeGroups();
        loadGroups();
    }

    private void observeGroups() {
        viewModel.getGroupsLiveData().observe(getViewLifecycleOwner(), groups -> {
            groupList.clear();
            groupList.addAll(groups);
            adapter.notifyDataSetChanged();

            tvNoGroups.setVisibility(groups.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void loadGroups() {
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        viewModel.loadUserGroups(email);
    }
}