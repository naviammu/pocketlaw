package com.example.pocketlaw;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_CONTACT_1 = 101;
    private static final int PICK_CONTACT_2 = 102;
    private static final int PICK_CONTACT_3 = 103;
    private static final int PERMISSIONS_REQUEST_READ_CONTACTS = 200;
    private static final int PICK_IMAGE_REQUEST = 201;

    private ImageView ivProfilePic, ivEditProfilePic;
    private TextInputEditText etName, etPhone, etEmail, etEmergency1, etEmergency2, etEmergency3, etSosMessage;
    private Button btnEdit, btnSave;

    private Uri profileImageUri = null;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userId = mAuth.getCurrentUser().getUid();

        // Initialize Views
        ivProfilePic = findViewById(R.id.ivProfilePic);
        ivEditProfilePic = findViewById(R.id.ivEditProfilePic);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);

        etEmergency1 = findViewById(R.id.etEmergency1);
        etEmergency2 = findViewById(R.id.etEmergency2);
        etEmergency3 = findViewById(R.id.etEmergency3);

        etSosMessage = findViewById(R.id.etSosMessage);

        btnEdit = findViewById(R.id.btnEdit);
        btnSave = findViewById(R.id.btnSave);

        setFieldsEnabled(false);
        btnSave.setVisibility(Button.GONE);

        loadUserData();

        // Enable edit
        btnEdit.setOnClickListener(v -> {
            setFieldsEnabled(true);
            btnSave.setVisibility(Button.VISIBLE);
            btnEdit.setVisibility(Button.GONE);
        });

        // Save profile
        btnSave.setOnClickListener(v -> saveProfileData());

        // Emergency contact selection
        etEmergency1.setOnClickListener(v -> pickContact(PICK_CONTACT_1));
        etEmergency2.setOnClickListener(v -> pickContact(PICK_CONTACT_2));
        etEmergency3.setOnClickListener(v -> pickContact(PICK_CONTACT_3));

        // Profile picture selection
        ivEditProfilePic.setOnClickListener(v -> selectImageFromGallery());
    }

    private void setFieldsEnabled(boolean enabled) {
        etName.setEnabled(enabled);
        etPhone.setEnabled(enabled);
        etEmail.setEnabled(enabled);
        etEmergency1.setEnabled(enabled);
        etEmergency2.setEnabled(enabled);
        etEmergency3.setEnabled(enabled);
        etSosMessage.setEnabled(enabled);
        ivEditProfilePic.setVisibility(enabled ? ImageView.VISIBLE : ImageView.GONE);
    }

    private void loadUserData() {
        DocumentReference docRef = db.collection("users").document(userId);
        docRef.get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String fullName = documentSnapshot.getString("fullName");
                etName.setText(fullName);
                etPhone.setText(documentSnapshot.getString("phone"));
                etEmail.setText(documentSnapshot.getString("email"));

                etEmergency1.setText(documentSnapshot.getString("emergency1"));
                etEmergency2.setText(documentSnapshot.getString("emergency2"));
                etEmergency3.setText(documentSnapshot.getString("emergency3"));

                etSosMessage.setText(documentSnapshot.getString("sosMessage"));

                String profilePicUrl = documentSnapshot.getString("profilePic");
                if (profilePicUrl != null && !profilePicUrl.isEmpty()) {
                    Glide.with(this)
                            .load(profilePicUrl)
                            .placeholder(R.drawable.ic_person)
                            .circleCrop()
                            .into(ivProfilePic);
                } else if (fullName != null && !fullName.isEmpty()) {
                    ivProfilePic.setImageBitmap(createLetterBitmap(Character.toUpperCase(fullName.charAt(0)), fullName));
                } else {
                    ivProfilePic.setImageResource(R.drawable.ic_person);
                }
            }
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show());
    }

    private void saveProfileData() {
        // Immediate validations
        if (TextUtils.isEmpty(etName.getText())) {
            etName.setError("Full Name required");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(etPhone.getText()) || etPhone.getText().length() < 10) {
            etPhone.setError("Valid Phone Number required");
            etPhone.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(etEmail.getText()) || !android.util.Patterns.EMAIL_ADDRESS.matcher(etEmail.getText()).matches()) {
            etEmail.setError("Valid Email required");
            etEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(etEmergency1.getText())) {
            etEmergency1.setError("Enter at least one emergency contact");
            etEmergency1.requestFocus();
            return;
        }

        Map<String, Object> profileData = new HashMap<>();
        profileData.put("fullName", etName.getText().toString().trim());
        profileData.put("phone", etPhone.getText().toString().trim());
        profileData.put("email", etEmail.getText().toString().trim());

        profileData.put("emergency1", etEmergency1.getText().toString().trim());
        profileData.put("emergency2", etEmergency2.getText().toString().trim());
        profileData.put("emergency3", etEmergency3.getText().toString().trim());

        profileData.put("sosMessage", etSosMessage.getText().toString().trim());

        if (profileImageUri != null) {
            profileData.put("profilePic", profileImageUri.toString());
        }

        db.collection("users").document(userId)
                .set(profileData, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ProfileActivity.this, "Profile saved successfully", Toast.LENGTH_SHORT).show();
                    setFieldsEnabled(false);
                    btnSave.setVisibility(Button.GONE);
                    btnEdit.setVisibility(Button.VISIBLE);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(ProfileActivity.this, "Failed to save profile", Toast.LENGTH_SHORT).show());
    }

    private void pickContact(int requestCode) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_CONTACTS}, PERMISSIONS_REQUEST_READ_CONTACTS);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        startActivityForResult(intent, requestCode);
    }

    private void selectImageFromGallery() {
        String permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        }
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PICK_IMAGE_REQUEST);
        } else openGallery();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if ((requestCode == PERMISSIONS_REQUEST_READ_CONTACTS || requestCode == PICK_IMAGE_REQUEST) &&
                grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permission granted. Tap the field again.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Permission is required.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == PICK_CONTACT_1 || requestCode == PICK_CONTACT_2 || requestCode == PICK_CONTACT_3) {
                Uri contactUri = data.getData();
                if (contactUri != null) {
                    String[] projection = {ContactsContract.CommonDataKinds.Phone.NUMBER};
                    try (Cursor cursor = getContentResolver().query(contactUri, projection, null, null, null)) {
                        if (cursor != null && cursor.moveToFirst()) {
                            int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                            String number = cursor.getString(numberIndex);

                            if (requestCode == PICK_CONTACT_1) etEmergency1.setText(number);
                            else if (requestCode == PICK_CONTACT_2) etEmergency2.setText(number);
                            else if (requestCode == PICK_CONTACT_3) etEmergency3.setText(number);
                        }
                    }
                }
            } else if (requestCode == PICK_IMAGE_REQUEST) {
                Uri imageUri = data.getData();
                if (imageUri != null) {
                    profileImageUri = imageUri;
                    try {
                        InputStream inputStream = getContentResolver().openInputStream(imageUri);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        if (bitmap != null) ivProfilePic.setImageBitmap(bitmap);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    // --- Helper methods for letter avatar ---
    private Bitmap createLetterBitmap(char letter, String fullName) {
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
        int hash = name.hashCode();
        int r = (hash >> 16) & 0xFF;
        int g = (hash >> 8) & 0xFF;
        int b = hash & 0xFF;

        r = (r + 128) % 256;
        g = (g + 128) % 256;
        b = (b + 128) % 256;

        return android.graphics.Color.rgb(r, g, b);
    }
}
