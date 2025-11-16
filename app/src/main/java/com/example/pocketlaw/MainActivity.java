package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private MaterialCardView studentLawButton, womenLawButton;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        studentLawButton = findViewById(R.id.studentLawButton);
        womenLawButton = findViewById(R.id.womenLawButton);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

//        // Set default selected item
//        bottomNavigationView.setSelectedItemId(R.id.nav_law);

        // Handle card clicks
        studentLawButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DocumentListActivity.class);
            intent.putExtra("collectionName", "StudentLaw");
            startActivity(intent);
        });

        womenLawButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DocumentListActivity.class);
            intent.putExtra("collectionName", "Women related rights");
            startActivity(intent);
        });

        // Handle bottom navigation clicks
        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

//                if (itemId == R.id.nav_law) {
//                    // Already in MainActivity
//                    return true;
//                }
                  if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                }
                else if (itemId == R.id.nav_sos) {
                    startActivity(new Intent(MainActivity.this, SOSActivity.class));
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_legal_advisors) {
                    startActivity(new Intent(MainActivity.this, LegalAdvisorsListActivity.class));
                    overridePendingTransition(0,0);
                    return true;
                } else if (itemId == R.id.nav_chats) {
                    // Open UserChatsActivity
                    startActivity(new Intent(MainActivity.this, UserChatsActivity.class));
                    overridePendingTransition(0,0);
                    return true;
                }

                return false;
            }
        });
    }
}
