package com.example.sprint1.model;

public class Invitation {

    private String id;
    private String groupId;
    private String senderEmail;
    private String receiverEmail;
    private InvitationStatus status;

    public Invitation() {
        // Required for firestore
    }

    public Invitation(String id,
                      String groupId,
                      String senderEmail,
                      String receiverEmail,
                      InvitationStatus status) {
        this.id = id;
        this.groupId = groupId;
        this.senderEmail = senderEmail;
        this.receiverEmail = receiverEmail;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getReceiverEmail() {
        return receiverEmail;
    }

    public void setReceiverEmail(String receiverEmail) {
        this.receiverEmail = receiverEmail;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }
}