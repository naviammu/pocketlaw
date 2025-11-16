//package com.example.pocketlaw;
//
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import java.util.List;
//
//public class ChatUserAdapter extends RecyclerView.Adapter<ChatUserAdapter.ViewHolder> {
//
//    public interface OnChatUserClickListener {
//        void onClick(LegalAdvisorChatsActivity.ChatUser chatUser);
//    }
//
//    private List<LegalAdvisorChatsActivity.ChatUser> chatUsers;
//    private OnChatUserClickListener listener;
//
//    public ChatUserAdapter(List<LegalAdvisorChatsActivity.ChatUser> chatUsers, OnChatUserClickListener listener) {
//        this.chatUsers = chatUsers;
//        this.listener = listener;
//    }
//
//    @NonNull
//    @Override
//    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext())
//                .inflate(android.R.layout.simple_list_item_1, parent, false);
//        return new ViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        LegalAdvisorChatsActivity.ChatUser chatUser = chatUsers.get(position);
//        holder.textView.setText(chatUser.anonymousName);
//
//        holder.itemView.setOnClickListener(v -> listener.onClick(chatUser));
//    }
//
//    @Override
//    public int getItemCount() {
//        return chatUsers.size();
//    }
//
//    static class ViewHolder extends RecyclerView.ViewHolder {
//        TextView textView;
//        public ViewHolder(@NonNull View itemView) {
//            super(itemView);
//            textView = itemView.findViewById(android.R.id.text1);
//        }
//    }
//}


package com.example.pocketlaw;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatUserAdapter extends RecyclerView.Adapter<ChatUserAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(LegalAdvisorChatsActivity.ChatUser chatUser);
    }

    private List<LegalAdvisorChatsActivity.ChatUser> chatUserList;
    private OnItemClickListener listener;

    public ChatUserAdapter(List<LegalAdvisorChatsActivity.ChatUser> chatUserList, OnItemClickListener listener) {
        this.chatUserList = chatUserList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LegalAdvisorChatsActivity.ChatUser user = chatUserList.get(position);
        holder.textUserName.setText(user.anonymousName);

        holder.textLastMessage.setVisibility(View.VISIBLE);
        holder.textTimestamp.setVisibility(View.VISIBLE);

        holder.textLastMessage.setText(user.lastMessage != null ? user.lastMessage : "No messages yet");
        holder.textTimestamp.setText(user.lastTimestamp != null ? user.lastTimestamp : "");


        holder.itemView.setOnClickListener(v -> listener.onItemClick(user));
    }

    @Override
    public int getItemCount() {
        return chatUserList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgUserAvatar;
        TextView textUserName, textLastMessage, textTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgUserAvatar = itemView.findViewById(R.id.imgUserAvatar);
            textUserName = itemView.findViewById(R.id.textUserName);
            textLastMessage = itemView.findViewById(R.id.textLastMessage);
            textTimestamp = itemView.findViewById(R.id.textTimestamp);
        }
    }
}
