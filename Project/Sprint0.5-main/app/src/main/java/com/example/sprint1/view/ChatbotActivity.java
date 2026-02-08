package com.example.sprint1.view;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.R;
import com.example.sprint1.model.ChatMessage;
import com.example.sprint1.model.FirestoreHelper;
import com.example.sprint1.viewmodel.ChatListViewModel;
import com.example.sprint1.viewmodel.ChatbotViewModel;

import java.util.ArrayList;
import java.util.List;

public class ChatbotActivity extends FinanceActivity {

    private ChatbotViewModel viewModel;

    private TextView placeholderTxt;
    private RecyclerView chatList;
    private Button menuBtn;
    private List<ChatMessage> messages;
    private ChatAdapter adapter;
    private EditText input;
    private ImageButton submit;
    private DrawerLayout drawerLayout;

    private ImageButton dashboardButton;
    private ImageButton expenseLogButton;
    private ImageButton budgetButton;
    private ImageButton savingsCircleButton;
    private ImageButton chatbotButton;
    private ImageButton profileButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chatbot);

        viewModel = new ViewModelProvider(this).get(ChatbotViewModel.class);
        viewModel.setReferencedChat(null);

        setupViews();
        setupRecyclerView();
        setupMenuButton();

        ChatListViewModel chatListViewModel = new ViewModelProvider(this).get(ChatListViewModel.class);

        RecyclerView chatListRecycler = findViewById(R.id.chatListRecycler);
        ChatListAdapter chatListAdapter = new ChatListAdapter(new ArrayList<>(), selectedChat -> {
            drawerLayout.closeDrawer(Gravity.START);
            viewModel.openChat(selectedChat.getChatId());
        });
        chatListRecycler.setLayoutManager(new LinearLayoutManager(this));
        chatListRecycler.setAdapter(chatListAdapter);

        chatListViewModel.getChats().observe(this, chatListAdapter::updateChats);
        chatListViewModel.loadChats();

        viewModel.getLoadedMessages().observe(this, msgs -> {
            messages.clear();
            messages.addAll(msgs);
            adapter.notifyDataSetChanged();
            chatList.scrollToPosition(messages.size() - 1);
        });

        setupSubmitButton();

        viewModel.getAiResponse().observe(this, response -> {
            if (!messages.isEmpty() && messages.get(messages.size() - 1).isTyping) {
                messages.remove(messages.size() - 1);
                adapter.notifyItemRemoved(messages.size());
            }
            messages.add(new ChatMessage(response, false));
            adapter.notifyItemInserted(messages.size() - 1);
            chatList.scrollToPosition(messages.size() - 1);
        });

        setupBottomNavBar(
                chatbotButton,
                dashboardButton,
                expenseLogButton,
                budgetButton,
                savingsCircleButton,
                chatbotButton,
                profileButton
        );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.chatbot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupViews() {
        placeholderTxt = findViewById(R.id.placeholderText);
        chatList = findViewById(R.id.chatList);
        input = findViewById(R.id.user_input);
        submit = findViewById(R.id.send_button);
        menuBtn = findViewById(R.id.menuButton);
        drawerLayout = findViewById(R.id.drawerLayout);

        dashboardButton = findViewById(R.id.nav_dashboard);
        expenseLogButton = findViewById(R.id.nav_expense_log);
        budgetButton = findViewById(R.id.nav_budget);
        savingsCircleButton = findViewById(R.id.nav_savings_circle);
        chatbotButton = findViewById(R.id.nav_chatbot);
        profileButton = findViewById(R.id.nav_profile);
    }

    private void setupRecyclerView() {
        messages = new ArrayList<>();
        adapter = new ChatAdapter(this, messages);

        chatList.setLayoutManager(new LinearLayoutManager(this));
        chatList.setAdapter(adapter);
    }

    private void setupSubmitButton() {
        submit.setOnClickListener(s -> {
            String userText = input.getText().toString().trim();

            if (userText.isEmpty()) {
                Toast.makeText(this, "Please enter a message first!", Toast.LENGTH_SHORT).show();
                return;
            }

            placeholderTxt.setVisibility(View.GONE);

            if (viewModel.isFirstMessage()) {
                showContextChoiceDialog(userText);
                return;
            }
            if (userText.toLowerCase().contains("summarize") && userText.toLowerCase().contains("spending")) {
                showSummaryRangeDialog(selectedRange -> {
                    // call ViewModel method for custom command
                    viewModel.sendSummaryCommand(selectedRange);

                    // display user message bubble
                    messages.add(new ChatMessage(userText, true));
                    adapter.notifyItemInserted(messages.size() - 1);
                    chatList.scrollToPosition(messages.size() - 1);
                });

                input.setText("");
                return;
            }

            input.setText("");

            sendUserMessage(userText);
            viewModel.sendPrompt(userText);
        });
    }

    private void sendUserMessage(String userText) {
        messages.add(new ChatMessage(userText, true));
        adapter.notifyItemInserted(messages.size() - 1);
        chatList.scrollToPosition(messages.size() - 1);
        input.setText("");

        ChatMessage typing = ChatMessage.typingBubble();
        messages.add(typing);
        adapter.notifyItemInserted(messages.size() - 1);
        chatList.scrollToPosition(messages.size() - 1);
    }

    private void showContextChoiceDialog(String prompt) {
        new AlertDialog.Builder(this)
                .setTitle("Continue from previous chat?")
                .setMessage("Would you like to include the summary of a previous chat?")
                .setPositiveButton("Choose Chat", (d, which) -> showChatSelectionDialog(prompt))
                .setNegativeButton("No", (d, which) -> {
                    viewModel.setReferencedChat(null);
                    sendUserMessage(prompt);
                    viewModel.sendPrompt(prompt);
                })
                .show();
    }

    private void showChatSelectionDialog(String prompt) {
        FirestoreHelper.getInstance().getAllChats(chats -> {
            String[] titles = new String[chats.size()];
            String[] ids = new String[chats.size()];
            for (int i = 0; i < chats.size(); i++) {
                titles[i] = chats.get(i).getTitle();
                ids[i] = chats.get(i).getChatId();
            }

            new AlertDialog.Builder(this)
                    .setTitle("Select a chat")
                    .setItems(titles, (d, index) -> {
                        viewModel.setReferencedChat(ids[index]);
                        sendUserMessage(prompt);
                        viewModel.sendPrompt(prompt);
                    })
                    .show();

        }, e -> Toast.makeText(this, "Failed to load chats.", Toast.LENGTH_SHORT).show());
    }

    private void setupMenuButton() {
        menuBtn.setOnClickListener(m -> {
            drawerLayout.openDrawer(Gravity.START);
        });
    }

    private void showSummaryRangeDialog(java.util.function.Consumer<String> callback) {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_summary_range);

        dialog.findViewById(R.id.btn_last7).setOnClickListener(v -> {
            callback.accept("last7");
            dialog.dismiss();
        });

        dialog.findViewById(R.id.btn_this_month).setOnClickListener(v -> {
            callback.accept("thisMonth");
            dialog.dismiss();
        });

        dialog.findViewById(R.id.btn_last_month).setOnClickListener(v -> {
            callback.accept("lastMonth");
            dialog.dismiss();
        });

        dialog.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
}
