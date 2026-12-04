package com.example.aptiai_project;

import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatVH> {

    public static class ChatMessage {
        public String text;
        public boolean isUser;

        public ChatMessage(String text, boolean isUser) {
            this.text = text;
            this.isUser = isUser;
        }
    }

    private final List<ChatMessage> messages;

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public ChatVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ChatVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatVH holder, int position) {
        ChatMessage msg = messages.get(position);
        holder.tvMessage.setText(msg.text);

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.chatCard.getLayoutParams();
        if (msg.isUser) {
            params.gravity = Gravity.END;
            holder.chatCard.setCardBackgroundColor(Color.parseColor("#BBDEFB"));
            holder.tvMessage.setTextColor(Color.BLACK);
        } else {
            params.gravity = Gravity.START;
            holder.chatCard.setCardBackgroundColor(Color.WHITE);
            holder.tvMessage.setTextColor(Color.BLACK);
        }
        holder.chatCard.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ChatVH extends RecyclerView.ViewHolder {
        TextView tvMessage;
        CardView chatCard;

        ChatVH(View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            chatCard = itemView.findViewById(R.id.chatCard);
        }
    }
}
