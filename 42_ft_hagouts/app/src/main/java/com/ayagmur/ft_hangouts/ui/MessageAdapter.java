package com.ayagmur.ft_hangouts.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ayagmur.ft_hangouts.R;
import com.ayagmur.ft_hangouts.model.Message;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends BaseAdapter {

    private List<Message> messages;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        MessageViewHolder holder;
        if (row == null) {
            row = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
            holder = new MessageViewHolder(row);
            row.setTag(holder);
        } else {
            holder = (MessageViewHolder) row.getTag();
        }
        Message msg = getItem(position);
        boolean isOut = msg.isSent();

        holder.tvBody.setText(msg.getBody());
        holder.tvTime.setText(timeFormat.format(new Date(msg.getTimestamp())));

        holder.row.setGravity(isOut ? Gravity.END : Gravity.START);

        GradientDrawable bubble = new GradientDrawable();
        bubble.setCornerRadius(24f);
        bubble.setColor(isOut ? Color.parseColor("#2563EB") : Color.parseColor("#E5E7EB"));
        holder.tvBody.setBackground(bubble);
        holder.tvBody.setTextColor(isOut ? Color.WHITE : Color.BLACK);
        return row;
    }

    @Override
    public int getCount() {
        return messages.size();
    }

    @Override
    public Message getItem(int position) {
        return messages.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    private static class MessageViewHolder {
        LinearLayout row;
        TextView tvBody;
        TextView tvTime;

        MessageViewHolder(View itemView) {
            row = itemView.findViewById(R.id.messageRow);
            tvBody = itemView.findViewById(R.id.tvMessageBody);
            tvTime = itemView.findViewById(R.id.tvMessageTime);
        }
    }
}
