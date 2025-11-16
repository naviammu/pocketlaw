package com.example.pocketlaw;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class UserChatsAdapter extends RecyclerView.Adapter<UserChatsAdapter.ViewHolder> {

    public interface OnChatClickListener {
        void onChatClick(ChatSummary summary);
    }

    private List<ChatSummary> summaries;
    private OnChatClickListener listener;

    public UserChatsAdapter(List<ChatSummary> summaries, OnChatClickListener listener) {
        this.summaries = summaries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_chat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatSummary summary = summaries.get(position);

        holder.tvName.setText(summary.getOtherDisplayName());

        holder.tvLastMessage.setText(
                summary.getLastMessagePreview() != null ? summary.getLastMessagePreview() : ""
        );

        if (summary.getLastTimestamp() != null) {
            Date date = summary.getLastTimestamp().toDate();
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
            holder.tvTimestamp.setText(sdf.format(date));
        } else {
            holder.tvTimestamp.setText("");
        }

        // --- Set profile letter avatar ---
        if (summary.getOtherDisplayName() != null && !summary.getOtherDisplayName().isEmpty()) {
            char firstLetter = Character.toUpperCase(summary.getOtherDisplayName().charAt(0));
            Bitmap letterBitmap = createLetterBitmap(firstLetter, summary.getOtherDisplayName());
            holder.ivProfilePic.setImageBitmap(letterBitmap);
        }

        holder.itemView.setOnClickListener(v -> listener.onChatClick(summary));
    }

    @Override
    public int getItemCount() {
        return summaries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvLastMessage, tvTimestamp;
        ImageView ivProfilePic; // added

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvLastMessage = itemView.findViewById(R.id.tvLastMessage);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            ivProfilePic = itemView.findViewById(R.id.ivProfilePic); // initialize
        }
    }

    // --- Helper method to create letter avatar ---
    private Bitmap createLetterBitmap(char letter, String fullName) {
        int size = 200;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);

        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColor(getColorForName(fullName));
        paint.setAntiAlias(true);
        canvas.drawCircle(size / 2, size / 2, size / 2, paint);

        paint.setColor(android.graphics.Color.WHITE);
        paint.setTextSize(100);
        paint.setTextAlign(android.graphics.Paint.Align.CENTER);
        android.graphics.Rect bounds = new android.graphics.Rect();
        String text = String.valueOf(letter);
        paint.getTextBounds(text, 0, text.length(), bounds);
        int x = size / 2;
        int y = size / 2 - bounds.centerY();
        canvas.drawText(text, x, y, paint);

        return bitmap;
    }

    private int getColorForName(String name) {
        int hash = name.hashCode();
        int r = (hash >> 16) & 0xFF;
        int g = (hash >> 8) & 0xFF;
        int b = hash & 0xFF;

        r = (r + 128) % 256;
        g = (g + 128) % 256;
        b = (b + 128) % 256;

        return android.graphics.Color.rgb(r, g, b);
    }
}

