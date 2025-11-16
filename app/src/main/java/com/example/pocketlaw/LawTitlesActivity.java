package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class LawTitlesActivity extends AppCompatActivity implements LawTitleAdapter.OnLawTitleClickListener {
    FirebaseFirestore db;
    RecyclerView lawTitleRecyclerView;
    LawTitleAdapter adapter;
    ArrayList<String> lawTitles = new ArrayList<>();
    ArrayList<String> lawIds = new ArrayList<>();
    String collectionName, documentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_law_titles);

        lawTitleRecyclerView = findViewById(R.id.lawTitleRecyclerView);
        collectionName = getIntent().getStringExtra("collectionName");
        documentId = getIntent().getStringExtra("documentId");

        // Setup RecyclerView
        lawTitleRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LawTitleAdapter(lawTitles, lawIds, this);
        lawTitleRecyclerView.setAdapter(adapter);

        // Load law titles from Firestore
        db = FirebaseFirestore.getInstance();
        db.collection(collectionName).document(documentId).collection("laws").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    lawTitles.clear();
                    lawIds.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        lawTitles.add(doc.getString("Title"));
                        lawIds.add(doc.getId());
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    @Override
    public void onLawTitleClick(String lawId, int position) {
        Intent intent = new Intent(this, LawDetailActivity.class);
        intent.putExtra("collectionName", collectionName);
        intent.putExtra("documentId", documentId);
        intent.putExtra("lawId", lawId);
        startActivity(intent);
    }
}
