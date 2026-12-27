package com.ayagmur.ft_hangouts.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ayagmur.ft_hangouts.R;
import com.ayagmur.ft_hangouts.model.Message;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<Message> messages;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message msg = messages.get(position);
        boolean isOut = msg.isSent();

        holder.tvBody.setText(msg.getBody());
        holder.tvTime.setText(timeFormat.format(new Date(msg.getTimestamp())));

        holder.row.setGravity(isOut ? Gravity.END : Gravity.START);

        GradientDrawable bubble = new GradientDrawable();
        bubble.setCornerRadius(24f);
        bubble.setColor(isOut ? Color.parseColor("#2563EB") : Color.parseColor("#E5E7EB"));
        holder.tvBody.setBackground(bubble);
        holder.tvBody.setTextColor(isOut ? Color.WHITE : Color.BLACK);
    }

    @Override
    public int getItemCount() {
        return messages != null ? messages.size() : 0;
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout row;
        TextView tvBody;
        TextView tvTime;

        MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            row = itemView.findViewById(R.id.messageRow);
            tvBody = itemView.findViewById(R.id.tvMessageBody);
            tvTime = itemView.findViewById(R.id.tvMessageTime);
        }
    }
}
