//package com.example.pocketlaw;
//
//import android.content.Intent;
//import android.os.Bundle;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.DocumentSnapshot;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.QuerySnapshot;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class LegalAdvisorChatsActivity extends AppCompatActivity {
//
//    private RecyclerView recyclerView;
//    private ChatUserAdapter adapter;
//    private List<ChatUser> chatUserList = new ArrayList<>();
//    private String advisorId;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_legal_advisor_chats);
//
//        recyclerView = findViewById(R.id.recyclerViewChats);
//        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//
//        adapter = new ChatUserAdapter(chatUserList, chatUser -> {
//            // Open one-to-one chat
//            Intent intent = new Intent(LegalAdvisorChatsActivity.this, ChatActivity.class);
//            intent.putExtra("chatId", chatUser.chatId);
//            intent.putExtra("otherDisplayName", chatUser.anonymousName);
//            startActivity(intent);
//        });
//
//        recyclerView.setAdapter(adapter);
//
//        // Get current advisor ID
//        advisorId = FirebaseAuth.getInstance().getCurrentUser().getUid();
//
//        fetchChatsForAdvisor();
//    }
//
//    private void fetchChatsForAdvisor() {
//        FirebaseFirestore.getInstance().collection("chats")
//                .whereArrayContains("participants", advisorId)
//                .get()
//                .addOnSuccessListener(queryDocumentSnapshots -> {
//                    chatUserList.clear();
//                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
//                        String chatId = doc.getId();
//                        List<String> participants = (List<String>) doc.get("participants");
//
//                        if (participants == null) continue;
//
//                        // Get the other user (not the advisor)
//                        String otherUserId = null;
//                        for (String uid : participants) {
//                            if (!uid.equals(advisorId)) {
//                                otherUserId = uid;
//                                break;
//                            }
//                        }
//
//                        if (otherUserId != null) {
//                            // Generate a unique anonymous name
//                            String anonName = "User" + otherUserId.substring(0, 6);
//
//                            chatUserList.add(new ChatUser(chatId, otherUserId, anonName));
//                        }
//                    }
//                    adapter.notifyDataSetChanged();
//                })
//                .addOnFailureListener(e ->
//                        Toast.makeText(this, "Failed to load chats: " + e.getMessage(), Toast.LENGTH_SHORT).show()
//                );
//    }
//
//    // Helper class for RecyclerView
//    public static class ChatUser {
//        public String chatId;
//        public String userId;
//        public String anonymousName;
//
//        public ChatUser(String chatId, String userId, String anonymousName) {
//            this.chatId = chatId;
//            this.userId = userId;
//            this.anonymousName = anonymousName;
//        }
//    }
//}


package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LegalAdvisorChatsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ChatUserAdapter adapter;
    private List<ChatUser> chatUserList = new ArrayList<>();
    private String advisorId;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_legal_advisor_chats);

        recyclerView = findViewById(R.id.recyclerViewChats);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ChatUserAdapter(chatUserList, chatUser -> {
            Intent intent = new Intent(LegalAdvisorChatsActivity.this, ChatActivity.class);
            intent.putExtra("chatId", chatUser.chatId);
            intent.putExtra("otherDisplayName", chatUser.anonymousName);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        advisorId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db = FirebaseFirestore.getInstance();

        listenForChats();
    }

    private void listenForChats() {
        db.collection("chats")
                .whereArrayContains("participants", advisorId)
                .addSnapshotListener((querySnapshot, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (querySnapshot == null) return;

                    chatUserList.clear();
                    for (DocumentSnapshot doc : querySnapshot) {
                        String chatId = doc.getId();
                        List<String> participants = (List<String>) doc.get("participants");
                        if (participants == null) continue;

                        // Identify the other user
                        String otherUserId = null;
                        for (String uid : participants) {
                            if (!uid.equals(advisorId)) {
                                otherUserId = uid;
                                break;
                            }
                        }

                        if (otherUserId != null) {
                            String anonName = "User" + otherUserId.substring(0, 6);

                            String lastMessage = doc.getString("lastMessage");
                            Date timestamp = doc.getDate("lastTimestamp");
                            String formattedTime = "";
                            if (timestamp != null) {
                                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                                formattedTime = sdf.format(timestamp);
                            }

                            chatUserList.add(new ChatUser(chatId, otherUserId, anonName, lastMessage, formattedTime));
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    public static class ChatUser {
        public String chatId;
        public String userId;
        public String anonymousName;
        public String lastMessage;
        public String lastTimestamp;

        public ChatUser(String chatId, String userId, String anonymousName, String lastMessage, String lastTimestamp) {
            this.chatId = chatId;
            this.userId = userId;
            this.anonymousName = anonymousName;
            this.lastMessage = lastMessage;
            this.lastTimestamp = lastTimestamp;
        }
    }
}
