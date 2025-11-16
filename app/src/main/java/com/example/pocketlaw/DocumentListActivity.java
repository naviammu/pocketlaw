package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class DocumentListActivity extends AppCompatActivity implements DocumentAdapter.OnDocumentClickListener {
    FirebaseFirestore db;
    RecyclerView documentRecyclerView;
    DocumentAdapter adapter;
    ArrayList<String> documentList = new ArrayList<>();
    String collectionName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_list);
        
        documentRecyclerView = findViewById(R.id.documentRecyclerView);
        collectionName = getIntent().getStringExtra("collectionName");

        // Setup RecyclerView
        documentRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DocumentAdapter(documentList, this);
        documentRecyclerView.setAdapter(adapter);

        // Load documents from Firestore
        db = FirebaseFirestore.getInstance();
        db.collection(collectionName).get().addOnSuccessListener(queryDocumentSnapshots -> {
            documentList.clear();
            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                documentList.add(doc.getId());
            }
            adapter.notifyDataSetChanged();
        });
    }

    @Override
    public void onDocumentClick(String documentId, int position) {
        Intent intent = new Intent(this, LawTitlesActivity.class);
        intent.putExtra("collectionName", collectionName);
        intent.putExtra("documentId", documentId);
        startActivity(intent);
    }
}

