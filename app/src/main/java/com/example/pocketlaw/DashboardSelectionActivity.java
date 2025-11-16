package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pocketlaw.LoginActivity;

public class DashboardSelectionActivity extends AppCompatActivity {

    // User section buttons
    private Button btnUserLogin, btnUserRegister;

    // Admin section buttons
//    private Button btnAdminLogin, btnAdminRegister;

    // Legal Awareness section buttons
    private Button btnLegalLogin, btnLegalRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_selection);

        // Initialize User section buttons
        btnUserLogin = findViewById(R.id.btnUserLogin);
        btnUserRegister = findViewById(R.id.btnUserRegister);

//        // Initialize Admin section buttons
//        btnAdminLogin = findViewById(R.id.btnAdminLogin);
//        btnAdminRegister = findViewById(R.id.btnAdminRegister);

        // Initialize Legal Awareness section buttons
        btnLegalLogin = findViewById(R.id.btnLegalLogin);
        btnLegalRegister = findViewById(R.id.btnLegalRegister);

        // Set click listeners for User section
        btnUserLogin.setOnClickListener(v -> {
            Toast.makeText(this, "User Login", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardSelectionActivity.this, com.example.pocketlaw.LoginActivity.class);
            intent.putExtra("userType", "user");
            startActivity(intent);
        });

        btnUserRegister.setOnClickListener(v -> {
            Toast.makeText(this, "User Registration", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardSelectionActivity.this, RegisterActivity.class);
            intent.putExtra("userType", "user");
            startActivity(intent);
        });


        // Set click listeners for Legal Awareness section
        btnLegalLogin.setOnClickListener(v -> {
            Toast.makeText(this, "Legal Awareness Login", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardSelectionActivity.this, LoginActivityAdivisor.class);
            intent.putExtra("userType", "legal");
            startActivity(intent);
        });

        btnLegalRegister.setOnClickListener(v -> {
            Toast.makeText(this, "Legal Awareness Registration", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DashboardSelectionActivity.this, LegalAdvisorRegisterActivity.class);
            intent.putExtra("userType", "legal");
            startActivity(intent);
        });
    }
}
