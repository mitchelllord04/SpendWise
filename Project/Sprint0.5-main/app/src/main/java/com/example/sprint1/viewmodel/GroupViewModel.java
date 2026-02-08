package com.example.sprint1.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprint1.model.Contribution;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Group;
import com.example.sprint1.model.Invitation;
import com.example.sprint1.model.Membership;

import java.util.function.Consumer;

import java.util.List;

public class GroupViewModel extends ViewModel {

    private final FirestoreHelper helper = FirestoreHelper.getInstance();

    private final MutableLiveData<List<Invitation>> invitationsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Group>> groupsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> periodContributionLiveData = new MutableLiveData<>();

    private Group currentGroup;

    public LiveData<Double> getPeriodContribution() {
        return periodContributionLiveData;
    }

    public void loadGroupContributionsForPeriod(String groupId, long start, long end) {
        helper.getGroup(groupId, group -> {
            currentGroup = group;
            sumContributionsFromGroup(group, start, end);
        });
    }

    public void sumContributionsFromGroup(Group group, long start, long end) {
        double total = 0;
        if (group.getContributions() != null) {
            for (Contribution c : group.getContributions()) {
                if (c.getDateMillis() >= start && c.getDateMillis() <= end) {
                    total += c.getAmount();
                }
            }
        }
        periodContributionLiveData.postValue(total);
    }

    public double getContributionForMember(String email) {
        if (currentGroup == null || currentGroup.getContributions() == null) {
            return 0;
        }

        double total = 0;
        for (Contribution c : currentGroup.getContributions()) {
            if (c.getUserEmail().equals(email)) {
                total += c.getAmount();
            }
        }
        return total;
    }

    public LiveData<List<Invitation>> getInvitationsLiveData() {
        return invitationsLiveData;
    }

    public LiveData<List<Group>> getGroupsLiveData() {
        return groupsLiveData;
    }

    public void loadInvitations(String email) {
        helper.getInvitationsForUser(email, invitationsLiveData::setValue);
    }

    public void createGroup(Group group,
                            Consumer<String> onSuccess,
                            Consumer<Exception> onFailure) {
        helper.createGroup(group, onSuccess, onFailure);
    }

    public void deleteGroup(String groupId, Runnable onSuccess, Consumer<Exception> onFailure) {
        helper.deleteGroup(groupId, onSuccess, onFailure);
    }

    public void getGroup(String groupId, Consumer<Group> onSuccess) {
        helper.getGroup(groupId, group -> {
            currentGroup = group;
            onSuccess.accept(group);
        });
    }

    public void sendInvitation(Invitation inv,
                               Consumer<Void> onSuccess,
                               Consumer<Exception> onFailure) {
        helper.sendInvitation(inv, onSuccess, onFailure);
    }

    public void acceptInvitation(String invitationId, String groupId, String email,
                                 Runnable onSuccess, Consumer<Exception> onFailure) {

        helper.acceptInvitation(
                invitationId,
                groupId,
                email,
                onSuccess,
                onFailure);
    }

    public void declineInvitation(String inviteId,
                                  Runnable onSuccess,
                                  Consumer<Exception> onFailure) {
        FirestoreHelper.getInstance().declineInvitation(inviteId, onSuccess, onFailure);
    }

    public void loadUserGroups(String email) {
        helper.getGroupsForUser(email, groupsLiveData::setValue);
    }

    public void loadMembersForGroup(String groupId, Consumer<List<Membership>> onSuccess) {
        helper.getMembersForGroup(groupId, onSuccess);
    }
}