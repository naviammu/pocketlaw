package com.example.pocketlaw;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private EditText edtMessage;
    private RecyclerView recyclerChat;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messagesList = new ArrayList<>();

    private FirebaseFirestore db;
    private String chatId;
    private String advisorId;
    private String otherDisplayName;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        edtMessage = findViewById(R.id.edtMessage);
        recyclerChat = findViewById(R.id.recyclerChat);

        db = FirebaseFirestore.getInstance();
        chatId = getIntent().getStringExtra("chatId");
        advisorId = getIntent().getStringExtra("advisorId");
        otherDisplayName = getIntent().getStringExtra("otherDisplayName");
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        setTitle(otherDisplayName);

        chatAdapter = new ChatAdapter(messagesList, currentUserId, this::deleteMessage);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerChat.setLayoutManager(layoutManager);
        recyclerChat.setAdapter(chatAdapter);

        findViewById(R.id.btnSend).setOnClickListener(v -> {
            String text = edtMessage.getText().toString().trim();
            if (!TextUtils.isEmpty(text)) {
                sendMessage(text);
                edtMessage.setText("");
            }
        });

        listenForMessages();
    }

    private void sendMessage(String messageText) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("senderId", currentUserId);
        msg.put("receiverId", advisorId);
        msg.put("text", messageText);
        msg.put("timestamp", FieldValue.serverTimestamp());

        db.collection("chats")
                .document(chatId)
                .collection("messages")
                .add(msg)
                .addOnSuccessListener(documentReference -> {
                    // Optional: get messageId if needed
                    String messageId = documentReference.getId();
                });

        // Update chat summary
        Map<String, Object> chatSummary = new HashMap<>();
        chatSummary.put("userId", currentUserId);
        chatSummary.put("advisorId", advisorId);
        chatSummary.put("lastMessage", messageText);
        chatSummary.put("lastTimestamp", FieldValue.serverTimestamp());

        db.collection("chats")
                .document(chatId)
                .set(chatSummary, com.google.firebase.firestore.SetOptions.merge());
    }

    private void listenForMessages() {
        db.collection("chats")
                .document(chatId)
                .collection("messages")
                .orderBy("timestamp")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null || snapshots == null) return;

                    for (DocumentChange dc : snapshots.getDocumentChanges()) {
                        if (dc.getType() == DocumentChange.Type.ADDED) {
                            String messageId = dc.getDocument().getId();
                            String senderId = dc.getDocument().getString("senderId");
                            String text = dc.getDocument().getString("text");
                            Timestamp timestamp = dc.getDocument().getTimestamp("timestamp");

                            messagesList.add(new ChatMessage(messageId, chatId, senderId, text, timestamp));
                            chatAdapter.notifyItemInserted(messagesList.size() - 1);
                            recyclerChat.scrollToPosition(messagesList.size() - 1);
                        }
                    }
                });
    }

    // Long-press delete callback
    private void deleteMessage(ChatMessage message) {
        if (!currentUserId.equals(message.getSender())) {
            Toast.makeText(this, "You can only delete your own messages", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("chats")
                .document(chatId)
                .collection("messages")
                .document(message.getMessageId())
                .delete()
                .addOnSuccessListener(unused -> {
                    int index = messagesList.indexOf(message);
                    if (index != -1) {
                        messagesList.remove(index);
                        chatAdapter.notifyItemRemoved(index);
                    }
                    Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(failure -> Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show());
    }
}
