package com.example.sprint1.model;

public enum InvitationStatus {
    PENDING,
    ACCEPTED,
    DECLINED;

    public static InvitationStatus fromValue(String value) {
        return InvitationStatus.valueOf(value.toUpperCase());
    }
}
