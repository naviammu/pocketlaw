package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class LegalAdvisorsListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private LegalAdvisorAdapter adapter;
    private List<LegalAdvisor> advisorList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_legal_advisors_list);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Legal Advisors");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerView = findViewById(R.id.recyclerViewAdvisors);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new LegalAdvisorAdapter(advisorList, advisor -> {
            // Open detail page
            Intent intent = new Intent(LegalAdvisorsListActivity.this, LegalAdvisorDetailActivity.class);
            intent.putExtra("advisor", advisor);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        fetchAdvisorsFromFirestore();
    }

    private void fetchAdvisorsFromFirestore() {
        FirebaseFirestore.getInstance().collection("legal_advisors")
                .whereEqualTo("status", "verified") // <-- Only verified advisors
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    advisorList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        LegalAdvisor advisor = doc.toObject(LegalAdvisor.class);
                        if (advisor != null) {
                            // Set advisorId to document ID if missing
                            if (advisor.getUserId() == null || advisor.getUserId().isEmpty()) {
                                advisor.setUserId(doc.getId());
                            }
                            advisorList.add(advisor);
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}


