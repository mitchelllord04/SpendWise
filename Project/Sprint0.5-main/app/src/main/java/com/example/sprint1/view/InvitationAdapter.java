package com.example.sprint1.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.R;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Invitation;
import com.example.sprint1.viewmodel.GroupViewModel;

import java.util.List;

public class InvitationAdapter extends RecyclerView.Adapter<InvitationAdapter.InviteViewHolder> {

    private final List<Invitation> invitations;
    private final GroupViewModel viewModel;
    private final String currentUserEmail;

    public InvitationAdapter(List<Invitation> invitations, GroupViewModel viewModel, String email) {
        this.invitations = invitations;
        this.viewModel = viewModel;
        this.currentUserEmail = email;
    }

    @NonNull
    @Override
    public InviteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invite, parent, false);
        return new InviteViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull InviteViewHolder holder, int position) {
        Invitation invite = invitations.get(position);

        holder.tvGroupInfo.setText("Loading group...");

        FirestoreHelper.getInstance().getGroupName(
                invite.getGroupId(),
                name -> holder.tvGroupInfo.setText(
                        "Group: " + name +
                                "\nFrom: " + invite.getSenderEmail() +
                                "\nStatus: " + invite.getStatus()
                ),
                e -> holder.tvGroupInfo.setText(
                        "Group: Unknown" +
                                "\nFrom: " + invite.getSenderEmail() +
                                "\nStatus: " + invite.getStatus()
                )
        );

        holder.btnAccept.setOnClickListener(v -> {
            viewModel.acceptInvitation(
                    invite.getId(),
                    invite.getGroupId(),
                    currentUserEmail,
                    () -> Toast.makeText(v.getContext(), "Invitation accepted!", Toast.LENGTH_SHORT).show(),
                    e -> Toast.makeText(v.getContext(), "Error accepting invitation", Toast.LENGTH_SHORT).show()
            );
        });

        holder.btnDecline.setOnClickListener(v -> {
            viewModel.declineInvitation(
                    invite.getId(),
                    () -> {
                        Toast.makeText(v.getContext(), "Invitation declined!", Toast.LENGTH_SHORT).show();
                        invitations.remove(invite);
                        notifyDataSetChanged();
                    },
                    e -> Toast.makeText(v.getContext(), "Error declining invitation", Toast.LENGTH_SHORT).show()
            );
        });
    }

    @Override
    public int getItemCount() {
        return invitations.size();
    }

    static class InviteViewHolder extends RecyclerView.ViewHolder {
        TextView tvGroupInfo;
        Button btnAccept, btnDecline;

        InviteViewHolder(View itemView) {
            super(itemView);
            tvGroupInfo = itemView.findViewById(R.id.tvGroupInfo);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnDecline = itemView.findViewById(R.id.btnDecline);
        }
    }

    public void updateData(List<Invitation> newData) {
        invitations.clear();
        invitations.addAll(newData);
        notifyDataSetChanged();
    }
}