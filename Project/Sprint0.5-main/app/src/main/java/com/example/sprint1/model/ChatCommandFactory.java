package com.example.sprint1.model;

import com.example.sprint1.viewmodel.SummarizeSpendingCommand;

public class ChatCommandFactory {

    public static ChatCommand getCommand(String commandText) {
        if (commandText.contains("summarize")) {
            return new SummarizeSpendingCommand();
        }
        return null;
    }
}

