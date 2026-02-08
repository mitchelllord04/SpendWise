package com.example.sprint1.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprint1.model.ChatMessage;
import com.example.sprint1.model.Gemini;
import com.example.sprint1.model.GeminiResponse;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.model.Expense;


import java.util.List;
import java.util.function.Consumer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatbotViewModel extends ViewModel {

    private final Gemini repo = new Gemini();
    private final MutableLiveData<String> aiResponse = new MutableLiveData<>();
    private final FirestoreHelper firestore = FirestoreHelper.getInstance();
    private final MutableLiveData<List<ChatMessage>> loadedMessages = new MutableLiveData<>();

    private String currentChatId = null;
    private String referencedChatId = null;
    private boolean isFirstMessage = true;

    public void setReferencedChat(String chatId) {
        this.referencedChatId = chatId;
    }

    public LiveData<String> getAiResponse() {
        return aiResponse;
    }

    private void ensureChatExists(String firstMessage, Runnable onReady) {
        if (!isFirstMessage) {
            onReady.run();
            return;
        }

        generateTitle(firstMessage, title -> {
            firestore.createChat(title, chatId -> {
                currentChatId = chatId;

                if (referencedChatId != null) {
                    firestore.updateReferencedChats(chatId,
                            List.of(referencedChatId),
                            () -> {},
                            e -> {});
                }

                isFirstMessage = false;
                onReady.run();
            }, e -> {
                isFirstMessage = false;
                onReady.run();
            });
        }, e -> {
            String fallback = "Chat - " + firstMessage;
            firestore.createChat(fallback, chatId -> {
                currentChatId = chatId;

                if (referencedChatId != null) {
                    firestore.updateReferencedChats(chatId,
                            List.of(referencedChatId),
                            () -> {},
                            ex -> {});
                }

                isFirstMessage = false;
                onReady.run();
            }, err -> {
                isFirstMessage = false;
                onReady.run();
            });
        });
    }

    private void generateTitle(String firstMessage,
                               Consumer<String> onSuccess,
                               Consumer<Exception> onFailure) {

        String prompt = "Create a short and concise chat title based on this message: \"" + firstMessage + "\" Only provide one, and do not format it with markdown";

        repo.generate(prompt).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    onSuccess.accept(response.body().getText());
                } else {
                    onFailure.accept(new Exception("Failed to generate title"));
                }
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                onFailure.accept(new Exception(t));
            }
        });
    }

    public void sendPrompt(String prompt) {
        if (prompt.trim().equalsIgnoreCase("faq")
                || prompt.toLowerCase().contains("faqs")
                || prompt.toLowerCase().contains("financial faqs")
                || prompt.toLowerCase().contains("questions")) {

            String faqResponse =
                    "Here are common personal finance FAQs:\n\n" +
                            "• What is a budget?\nA plan to track and control spending.\n\n" +
                            "• How much should I save monthly?\nMany aim for 20% of take-home income.\n\n" +
                            "• What is an emergency fund?\nSavings to cover 3–6 months of expenses.\n\n" +
                            "• How do I build credit?\nPay bills on time and keep credit usage under 30%.\n\n" +
                            "• What is the 50/30/20 rule?\n50% needs, 30% wants, 20% savings.\n\n" +
                            "• How do I pay off debt faster?\nTry Debt Snowball or Avalanche strategies.\n\n" +
                            "• Should I invest?\nLong-term investing grows wealth beyond savings.\n\n" +
                            "• How do I avoid overspending?\nTrack daily expenses and set category limits.\n\n" +
                            "• Checking vs Savings?\nChecking for spending, savings for storage.\n\n" +
                            "Ask me: 'Explain avalanche method' or 'Help me build an emergency fund.'";

            aiResponse.setValue(faqResponse);

            if (currentChatId != null) {
                saveCustomChatResponse(prompt, faqResponse);
            }
            return;
        }

        if (prompt.toLowerCase().contains("tips") ||
                prompt.toLowerCase().contains("budgeting tips") ||
                prompt.toLowerCase().contains("personal advice")) {

            firestore.getUserExpenses(expenses -> {
                double total = 0;
                double biggest = 0;
                String biggestCat = "General";

                for (Expense e : expenses) {
                    total += e.getAmount();
                    if (e.getAmount() > biggest) {
                        biggest = e.getAmount();
                        biggestCat = e.getCategory().name();
                    }
                }

                String response =
                        "Personalized Budgeting Tips Based on Your Spending:\n\n" +
                                "• Highest spending category:\n  " + biggestCat + "\n\n" +
                                "• Consider reducing expenses in this category to increase savings.\n\n" +
                                "• Track expenses daily and review spending at the end of the week.\n\n" +
                                "• Try applying the 50 / 30 / 20 rule:\n" +
                                "  50% needs, 30% wants, 20% savings.\n\n" +
                                "• Set category-specific limits and monitor progress.\n\n" +
                                "Ask follow-ups like:\n" +
                                "  \"How do I save more on food?\"\n" +
                                "  \"How do I cut costs on rent?\"";

                aiResponse.postValue(response);

                if (currentChatId != null) {
                    saveCustomChatResponse(prompt, response);
                }
            }, e -> aiResponse.postValue("Unable to analyze spending right now."));

            return;
        }

        if (prompt.toLowerCase().contains("compare") ||
                prompt.toLowerCase().contains("performance") ||
                prompt.toLowerCase().contains("last month")) {

            firestore.getUserExpenses(expenses -> {

                double thisMonthTotal = 0;
                double lastMonthTotal = 0;

                long now = System.currentTimeMillis();
                long startThisMonth;
                long startLastMonth;

                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
                startThisMonth = cal.getTimeInMillis();

                cal.add(java.util.Calendar.MONTH, -1);
                startLastMonth = cal.getTimeInMillis();

                double biggestDiff = 0;
                String biggestCategory = "General";
                java.util.Map<String, Double> thisMap = new java.util.HashMap<>();
                java.util.Map<String, Double> lastMap = new java.util.HashMap<>();

                for (Expense e : expenses) {
                    long t = e.getDate();
                    String cat = e.getCategory().name();

                    if (t >= startThisMonth) {
                        thisMonthTotal += e.getAmount();
                        thisMap.put(cat, thisMap.getOrDefault(cat, 0.0) + e.getAmount());
                    } else if (t >= startLastMonth && t < startThisMonth) {
                        lastMonthTotal += e.getAmount();
                        lastMap.put(cat, lastMap.getOrDefault(cat, 0.0) + e.getAmount());
                    }
                }

                for (String cat : thisMap.keySet()) {
                    double diff = thisMap.get(cat) - lastMap.getOrDefault(cat, 0.0);
                    if (Math.abs(diff) > Math.abs(biggestDiff)) {
                        biggestDiff = diff;
                        biggestCategory = cat;
                    }
                }

                String comparisonResponse = String.format(
                        "Spending Comparison Report:\n\n" +
                                "• Last Month Total: $%.2f\n" +
                                "• This Month Total: $%.2f\n\n" +
                                "• Difference: $%.2f (%s)\n\n" +
                                "• Largest change was in: %s\n" +
                                "%s",
                        lastMonthTotal,
                        thisMonthTotal,
                        (thisMonthTotal - lastMonthTotal),
                        (thisMonthTotal > lastMonthTotal ? "increase" : "decrease"),
                        biggestCategory,
                        "Try reviewing expenses in this area and adjusting your budget accordingly."
                );

                aiResponse.postValue(comparisonResponse);

                if (currentChatId != null) {
                    saveCustomChatResponse(prompt, comparisonResponse);
                }

            }, e -> aiResponse.postValue("Unable to compare spending right now."));

            return;
        }

        if (isFirstMessage && referencedChatId != null) {
            firestore.getChatSummary(
                    referencedChatId,
                    summary -> continueSendPrompt(prompt, summary),
                    e -> continueSendPrompt(prompt, null)
            );
            return;
        }

        if (currentChatId != null) {
            firestore.getChatSummary(
                    currentChatId,
                    summary -> continueSendPrompt(prompt, summary),
                    e -> continueSendPrompt(prompt, null)
            );
        } else {
            continueSendPrompt(prompt, null);
        }
    }

    private void continueSendPrompt(String prompt, String contextSummary) {
        ensureChatExists(prompt, () -> {

            String finalPrompt;

            if (contextSummary != null) {
                finalPrompt =
                        "You MUST use the following prior conversation summary as context for this question.\n" +
                                "DO NOT ignore it. Treat it as information directly given by the user.\n\n" +
                                "=== PRIOR CHAT SUMMARY ===\n" +
                                contextSummary + "\n" +
                                "==========================\n\n" +
                                "Now respond to the user's new message:\n" + prompt;
            } else {
                finalPrompt = prompt;
            }

            ChatMessage userMsg = new ChatMessage(prompt, true);
            firestore.saveChatMessage(currentChatId, userMsg, () -> {}, e -> {});

            repo.generate(finalPrompt).enqueue(new Callback<GeminiResponse>() {
                @Override
                public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                    String text = (response.isSuccessful() && response.body() != null)
                            ? response.body().getText()
                            : "Error: " + response.code();

                    aiResponse.postValue(text);

                    ChatMessage botMsg = new ChatMessage(text, false);
                    firestore.saveChatMessage(currentChatId, botMsg, () -> {}, e -> {});

                    firestore.getChatMessages(currentChatId,
                            history -> updateSummary(currentChatId, history),
                            err -> {});
                }

                @Override
                public void onFailure(Call<GeminiResponse> call, Throwable t) {
                    String text = "Error: " + t.getMessage();
                    aiResponse.postValue(text);

                    ChatMessage botMsg = new ChatMessage(text, false);
                    firestore.saveChatMessage(currentChatId, botMsg, () -> {}, e -> {});

                    firestore.getChatMessages(currentChatId,
                            history -> updateSummary(currentChatId, history),
                            err -> {});
                }
            });
        });
    }

    public LiveData<List<ChatMessage>> getLoadedMessages() {
        return loadedMessages;
    }

    public void openChat(String chatId) {
        currentChatId = chatId;
        isFirstMessage = false;
        referencedChatId = null;

        firestore.getChatMessages(
                chatId,
                loadedMessages::postValue,
                e -> {}
        );
    }

    private void updateSummary(String chatId, List<ChatMessage> history) {
        StringBuilder sb = new StringBuilder();
        for (ChatMessage msg : history) {
            sb.append(msg.isUser ? "User: " : "AI: ");
            sb.append(msg.text).append("\n");
        }

        String prompt = "Summarize this chat in 2-4 sentences and do not use markdown:\n" + sb;

        repo.generate(prompt).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call, Response<GeminiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String summary = response.body().getText();
                    firestore.updateChatSummary(chatId, summary, () -> {}, e -> {});
                }
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {}
        });
    }

    public boolean isFirstMessage() {
        return isFirstMessage;
    }

    public void sendSummaryCommand(String range) {

        if (currentChatId != null) {
            ChatMessage userMsg = new ChatMessage("Summarize spending (" + range + ")", true);
            firestore.saveChatMessage(currentChatId, userMsg, () -> {}, e -> {});
        }

        firestore.getUserExpenses(expenses -> {
            double total = computeTotal(expenses, range);

            String result = "Here is your spending summary (" + range + "): $" + total;

            aiResponse.postValue(result);

            if (currentChatId != null) {
                firestore.saveChatMessage(currentChatId, new ChatMessage(result, false), () -> {}, e -> {});
            }

        }, error -> aiResponse.postValue("Unable to summarize your spending right now."));
    }

    private double computeTotal(List<Expense> expenses, String range) {
        long now = System.currentTimeMillis();
        long target;

        switch (range) {
            case "last7":
                target = now - (7L * 24 * 60 * 60 * 1000);
                break;
            case "lastMonth":
                target = now - (30L * 24 * 60 * 60 * 1000);
                break;
            default: // thisMonth
                java.util.Calendar start = java.util.Calendar.getInstance();
                start.set(java.util.Calendar.DAY_OF_MONTH, 1);
                target = start.getTimeInMillis();
                break;
        }

        double total = 0;
        for (Expense e : expenses) {
            if (e.getDate() >= target) {
                total += e.getAmount();
            }
        }
        return total;
    }

    private void saveCustomChatResponse(String prompt, String botResponse) {
        if (currentChatId == null) {
            return;
        }

        firestore.saveChatMessage(currentChatId,
                new ChatMessage(prompt, true),
                () -> {}, e -> {});

        firestore.saveChatMessage(currentChatId,
                new ChatMessage(botResponse, false),
                () -> {}, e -> {});

        firestore.getChatMessages(
                currentChatId,
                history -> updateSummary(currentChatId, history),
                err -> {}
        );
    }
}
