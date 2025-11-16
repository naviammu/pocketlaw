package com.example.pocketlaw;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

public class LawDetailActivity extends AppCompatActivity {
    TextView titleView, descriptionView;
    MaterialButton btnEnglish, btnHindi, btnTamil;
    FirebaseFirestore db;
    String collectionName, documentId, lawId;

    // Store all language content
    private String englishTitle, englishDescription;
    private String hindiTitle, hindiDescription;
    private String tamilTitle, tamilDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_law_detail);

        // Setup toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setDisplayShowHomeEnabled(true);
                getSupportActionBar().setTitle("Law Details");
            }
            toolbar.setTitleTextAppearance(this, R.style.BoldToolbarTitle);
        }

        // Views
        titleView = findViewById(R.id.lawTitle);
        descriptionView = findViewById(R.id.lawDescription);
        btnEnglish = findViewById(R.id.btnEnglish);
        btnHindi = findViewById(R.id.btnHindi);
        btnTamil = findViewById(R.id.btnTamil);

        // Get extras
        collectionName = getIntent().getStringExtra("collectionName");
        documentId = getIntent().getStringExtra("documentId");
        lawId = getIntent().getStringExtra("lawId");

        if (collectionName == null || documentId == null || lawId == null) {
            Toast.makeText(this, "Error: Missing data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        // Load law details
        db.collection(collectionName).document(documentId).collection("laws").document(lawId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        // English
                        englishTitle = doc.getString("Title");
                        englishDescription = doc.getString("Description");

                        // Hindi
                        hindiTitle = doc.getString("Title_hi");
                        hindiDescription = doc.getString("Description_hi");

                        // Tamil
                        tamilTitle = doc.getString("Title_ta");
                        tamilDescription = doc.getString("Description_ta");

                        // Default language → English
                        showEnglish();

                        // Disable buttons if translation missing
                        updateLanguageButtons();
                    } else {
                        Toast.makeText(this, "Law not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading law details", Toast.LENGTH_SHORT).show();
                    finish();
                });

        // Button click listeners
        btnEnglish.setOnClickListener(v -> showEnglish());
        btnHindi.setOnClickListener(v -> showHindi());
        btnTamil.setOnClickListener(v -> showTamil());
    }

    private void showEnglish() {
        titleView.setText(englishTitle != null ? englishTitle : "Title not available");
        descriptionView.setText(englishDescription != null ? englishDescription : "Description not available");
    }

    private void showHindi() {
        titleView.setText(hindiTitle != null ? hindiTitle : (englishTitle != null ? englishTitle : "Title not available in Hindi"));
        descriptionView.setText(hindiDescription != null ? hindiDescription : (englishDescription != null ? englishDescription : "Description not available in Hindi"));
    }

    private void showTamil() {
        titleView.setText(tamilTitle != null ? tamilTitle : (englishTitle != null ? englishTitle : "Title not available in Tamil"));
        descriptionView.setText(tamilDescription != null ? tamilDescription : (englishDescription != null ? englishDescription : "Description not available in Tamil"));
    }

    private void updateLanguageButtons() {
        // Disable Hindi button if no Hindi content
        boolean hasHindi = (hindiTitle != null && !hindiTitle.isEmpty()) ||
                (hindiDescription != null && !hindiDescription.isEmpty());
        if (!hasHindi) {
            btnHindi.setEnabled(false);
            btnHindi.setAlpha(0.5f);
        }

        // Disable Tamil button if no Tamil content
        boolean hasTamil = (tamilTitle != null && !tamilTitle.isEmpty()) ||
                (tamilDescription != null && !tamilDescription.isEmpty());
        if (!hasTamil) {
            btnTamil.setEnabled(false);
            btnTamil.setAlpha(0.5f);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}


