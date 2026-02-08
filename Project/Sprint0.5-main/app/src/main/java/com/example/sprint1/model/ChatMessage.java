package com.example.sprint1.model;

import com.google.firebase.Timestamp;

public class ChatMessage {
    public String text;
    public boolean isUser;
    public boolean isTyping;
    private Timestamp timestamp;

    public ChatMessage() {

    }

    public ChatMessage(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
        this.isTyping = false;
        this.timestamp = Timestamp.now();
    }

    public static ChatMessage typingBubble() {
        ChatMessage m = new ChatMessage("", false);
        m.isTyping = true;
        return m;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isUser() {
        return isUser;
    }

    public void setUser(boolean user) {
        isUser = user;
    }

    public boolean isTyping() {
        return isTyping;
    }

    public void setTyping(boolean typing) {
        isTyping = typing;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}