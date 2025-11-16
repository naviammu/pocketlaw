package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class UserDashboardActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        mAuth = FirebaseAuth.getInstance();

        // Only show if logged in
        if (mAuth.getCurrentUser() != null) {
            bottomNavigationView = findViewById(R.id.bottom_navigation);

            bottomNavigationView.setOnItemSelectedListener(item -> {
                int id = item.getItemId();

//                if (id == R.id.nav_law) {
//                    Intent intent = new Intent(UserDashboardActivity.this, MainActivity.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
//                    startActivity(intent);
//                    overridePendingTransition(0,0); // No animation for smooth switch
//                    return true;
//                }
                if (id == R.id.nav_sos) {
                    Intent intent = new Intent(UserDashboardActivity.this, SOSActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    overridePendingTransition(0,0);
                    return true;
                }
                else if (id == R.id.nav_profile) {
                    Intent intent = new Intent(UserDashboardActivity.this, ProfileActivity.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
//                    overridePendingTransition(0,0);
                    return true;
                }
                return false;
            });


            // Default selection
//            bottomNavigationView.setSelectedItemId(R.id.nav_law);
        } else {
            finish(); // redirect to login
        }
    }
}


