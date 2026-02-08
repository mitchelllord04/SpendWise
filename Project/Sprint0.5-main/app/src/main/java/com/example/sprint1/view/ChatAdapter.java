package com.example.sprint1.view;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.Spanned;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprint1.R;
import com.example.sprint1.model.ChatMessage;

import java.util.List;

import io.noties.markwon.Markwon;
import io.noties.markwon.html.HtmlPlugin;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_USER = 1;
    private static final int TYPE_AI = 2;
    private static final int TYPE_TYPING = 3;

    private final List<ChatMessage> messages;
    private final Markwon markwon;
    private final Handler main = new Handler(Looper.getMainLooper());

    public ChatAdapter(Context context, List<ChatMessage> messages) {
        this.messages = messages;
        this.markwon = Markwon.builder(context)
                .usePlugin(HtmlPlugin.create())
                .build();
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage m = messages.get(position);
        if (m.isTyping) return TYPE_TYPING;
        return m.isUser ? TYPE_USER : TYPE_AI;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == TYPE_USER) {
            return new UserHolder(inflater.inflate(R.layout.user_bubble, parent, false));
        }

        if (viewType == TYPE_AI) {
            return new AiHolder(inflater.inflate(R.layout.ai_bubble, parent, false));
        }

        return new TypingHolder(inflater.inflate(R.layout.ai_typing_bubble, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);

        if (holder instanceof TypingHolder) {
            animateDots(((TypingHolder) holder).typingText);
            return;
        }

        TextView tv = (holder instanceof UserHolder)
                ? ((UserHolder) holder).messageText
                : ((AiHolder) holder).messageText;

        new Thread(() -> {
            Spanned parsed = markwon.render(markwon.parse(msg.text));
            main.post(() -> markwon.setParsedMarkdown(tv, parsed));
        }).start();
    }

    private void animateDots(TextView tv) {
        tv.postDelayed(new Runnable() {
            int dots = 1;

            @Override
            public void run() {
                dots = (dots % 3) + 1;
                tv.setText("•".repeat(dots));
                tv.postDelayed(this, 450);
            }
        }, 450);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class UserHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        UserHolder(@NonNull View v) {
            super(v);
            messageText = v.findViewById(R.id.message_text);
        }
    }

    static class AiHolder extends RecyclerView.ViewHolder {
        TextView messageText;
        AiHolder(@NonNull View v) {
            super(v);
            messageText = v.findViewById(R.id.message_text);
        }
    }

    static class TypingHolder extends RecyclerView.ViewHolder {
        TextView typingText;
        TypingHolder(@NonNull View v) {
            super(v);
            typingText = v.findViewById(R.id.typing_text);
        }
    }
}