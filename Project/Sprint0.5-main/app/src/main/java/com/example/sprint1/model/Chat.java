package com.example.sprint1.model;

import com.google.firebase.Timestamp;

import java.util.List;
import java.util.ArrayList;

public class Chat {
    private String chatId;
    private String title;
    private String summary;
    private Timestamp createdAt;
    private Timestamp lastUpdated;
    private List<String> referencedChatIds;

    // Required empty constructor for Firestore
    public Chat() {}

    public Chat(String chatId, String title) {
        this.chatId = chatId;
        this.title = title;
        this.summary = "";
        this.createdAt = Timestamp.now();
        this.lastUpdated = Timestamp.now();
        this.referencedChatIds = new ArrayList<>();
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Timestamp lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public List<String> getReferencedChatIds() {
        if (referencedChatIds == null) {
            referencedChatIds = new ArrayList<>();
        }

        return referencedChatIds;
    }

    public void setReferencedChatIds(List<String> referencedChatIds) {
        this.referencedChatIds = referencedChatIds;
    }
}
