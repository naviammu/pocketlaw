
package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UserChatsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserChatsAdapter adapter;
    private List<ChatSummary> chatSummaries = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_chats);

        recyclerView = findViewById(R.id.recyclerViewUserChats);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UserChatsAdapter(chatSummaries, summary -> {
            Intent intent = new Intent(UserChatsActivity.this, ChatActivity.class);
            intent.putExtra("chatId", summary.getChatId());
            intent.putExtra("otherDisplayName", summary.getOtherDisplayName());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        fetchUserChats();
    }

    private void fetchUserChats() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("chat_summaries")
                .whereArrayContains("participants", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    chatSummaries.clear();

                    for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        ChatSummary summary = doc.toObject(ChatSummary.class);

                        // Fetch last message and timestamp directly from chats collection
                        db.collection("chats")
                                .document(summary.getChatId())
                                .get()
                                .addOnSuccessListener(chatDoc -> {
                                    if (chatDoc.exists()) {
                                        String lastMsg = chatDoc.getString("lastMessage");
                                        Timestamp ts = chatDoc.getTimestamp("lastTimestamp");

                                        summary.setLastMessagePreview(lastMsg);
                                        summary.setLastTimestamp(ts);

                                        adapter.notifyDataSetChanged(); // update RecyclerView
                                    }
                                });

                        chatSummaries.add(summary);
                    }

                    // Optional: sort by lastTimestamp after all fetched
                    Collections.sort(chatSummaries, (c1, c2) -> {
                        long t1 = c1.getLastTimestamp() != null ? c1.getLastTimestamp().toDate().getTime() : 0;
                        long t2 = c2.getLastTimestamp() != null ? c2.getLastTimestamp().toDate().getTime() : 0;
                        return Long.compare(t2, t1);
                    });

                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(UserChatsActivity.this, "Failed to fetch chats", Toast.LENGTH_SHORT).show();
                });
    }
}
