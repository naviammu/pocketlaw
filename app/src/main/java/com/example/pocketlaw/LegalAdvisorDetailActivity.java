package com.example.pocketlaw;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.InputStream;
import java.util.List;

public class LegalAdvisorDetailActivity extends AppCompatActivity {

    private LegalAdvisor advisor;

    private ImageView ivProfilePic;
    private TextView tvLanguages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_legal_advisor_detail);

        // Set up toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Legal Advisor Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        advisor = (LegalAdvisor) getIntent().getSerializableExtra("advisor");
        if (advisor == null) {
            Toast.makeText(this, "Error loading advisor details", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupUI();
        setupClickListeners();
        loadProfilePicture();
    }

    private void initViews() {
        ivProfilePic = findViewById(R.id.ivProfilePic);
        tvLanguages = findViewById(R.id.textLanguages);
    }

    private void setupUI() {
        // Profile information
        TextView textFullName = findViewById(R.id.textFullName);
        TextView textSpecialization = findViewById(R.id.textSpecialization);

        textFullName.setText(advisor.getFullName());
        textSpecialization.setText(advisor.getSpecialization());

        // Contact information
        TextView textPhone = findViewById(R.id.textPhone);
        TextView textEmail = findViewById(R.id.textEmail);

        textPhone.setText(advisor.getPhone());
        textEmail.setText(advisor.getEmail());

        // Professional information
        TextView textQualification = findViewById(R.id.textQualification);
        TextView textExperience = findViewById(R.id.textExperience);
        TextView textBarCouncil = findViewById(R.id.textBarCouncil);
        TextView textWorkplace = findViewById(R.id.textWorkplace);
        TextView textInstitution = findViewById(R.id.textInstitution);
        TextView textCityState = findViewById(R.id.textCityState);

        textQualification.setText(advisor.getQualification());
        textExperience.setText(advisor.getExperience() + " years");
        textBarCouncil.setText(advisor.getBarCouncilNumber());
        textWorkplace.setText(advisor.getWorkplace());
        textInstitution.setText(advisor.getInstitution());
        textCityState.setText(advisor.getCityState());

        // Languages
        List<String> languages = advisor.getLanguages();
        if (languages != null && !languages.isEmpty()) {
            tvLanguages.setText(android.text.TextUtils.join(", ", languages));
        } else {
            tvLanguages.setText("Not specified");
        }
    }

    private void setupClickListeners() {
        // Call button
        Button buttonCall = findViewById(R.id.buttonCall);
        buttonCall.setOnClickListener(v -> {
            String phone = advisor.getPhone();
            if (phone != null && !phone.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + phone));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            }
        });

        // Email button
        Button buttonEmail = findViewById(R.id.buttonEmail);
        buttonEmail.setOnClickListener(v -> {
            String email = advisor.getEmail();
            if (email != null && !email.isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:" + email));
                intent.putExtra(Intent.EXTRA_SUBJECT, "Legal Consultation Request");
                intent.putExtra(Intent.EXTRA_TEXT, "Dear " + advisor.getFullName() + ",\n\nI would like to schedule a legal consultation with you.\n\nBest regards,\n[Your Name]");
                startActivity(Intent.createChooser(intent, "Send Email"));
            } else {
                Toast.makeText(this, "Email not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProfilePicture() {
        String profilePicUri = advisor.getProfilePicUri();  // <-- updated
        String fullName = advisor.getFullName();

        if (profilePicUri != null && !profilePicUri.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(profilePicUri);
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) ivProfilePic.setImageBitmap(bitmap);
                else ivProfilePic.setImageBitmap(createLetterBitmap(fullName));
            } catch (Exception e) {
                ivProfilePic.setImageBitmap(createLetterBitmap(fullName));
            }
        } else {
            ivProfilePic.setImageBitmap(createLetterBitmap(fullName));
        }
    }


    private Bitmap createLetterBitmap(String fullName) {
        char letter = fullName != null && !fullName.isEmpty() ? Character.toUpperCase(fullName.charAt(0)) : 'A';
        int size = 200;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);

        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColor(getColorForName(fullName));
        paint.setAntiAlias(true);
        canvas.drawCircle(size / 2, size / 2, size / 2, paint);

        paint.setColor(android.graphics.Color.WHITE);
        paint.setTextSize(100);
        paint.setTextAlign(android.graphics.Paint.Align.CENTER);
        android.graphics.Rect bounds = new android.graphics.Rect();
        String text = String.valueOf(letter);
        paint.getTextBounds(text, 0, text.length(), bounds);
        int x = size / 2;
        int y = size / 2 - bounds.centerY();
        canvas.drawText(text, x, y, paint);

        return bitmap;
    }

    private int getColorForName(String name) {
        int hash = name != null ? name.hashCode() : 0;
        int r = (hash >> 16) & 0xFF;
        int g = (hash >> 8) & 0xFF;
        int b = hash & 0xFF;
        r = (r + 128) % 256;
        g = (g + 128) % 256;
        b = (b + 128) % 256;
        return android.graphics.Color.rgb(r, g, b);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
