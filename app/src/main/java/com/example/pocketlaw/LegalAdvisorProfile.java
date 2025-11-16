package com.example.pocketlaw;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LegalAdvisorProfile extends AppCompatActivity {

    private EditText etName, etPhone, etQualification, etInstitution, etWorkplace, etExperience, etCityState, etBarCouncilNumber;
    private com.google.android.material.textfield.TextInputLayout layoutFullName, layoutPhone, layoutQualification, layoutInstitution, layoutWorkplace, layoutExperience, layoutCityState, layoutBarCouncil;
    private Spinner spinnerSpecialization;
    private TextView tvEmail;
    private Button btnSave, btnEdit;
    private ProgressBar progressBar;
    private CheckBox cbTamil, cbEnglish, cbHindi;
    private ImageView ivProfilePic, ivEditProfilePic;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String documentId; // Firestore document ID of the current advisor
    private boolean isEditMode = false;
    private Bitmap selectedImageBitmap;
    private String selectedImageUri; // Store the selected image URI
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 2;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_legal_advisor_profile);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Initialize views
        etName = findViewById(R.id.etFullName);
        tvEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etQualification = findViewById(R.id.etQualification);
        etInstitution = findViewById(R.id.etInstitution);
        etWorkplace = findViewById(R.id.etWorkplace);
        etExperience = findViewById(R.id.etExperience);
        etCityState = findViewById(R.id.etCityState);
        etBarCouncilNumber = findViewById(R.id.etBarCouncilNumber);
        spinnerSpecialization = findViewById(R.id.spinnerSpecialization);
        cbTamil = findViewById(R.id.cbTamil);
        cbEnglish = findViewById(R.id.cbEnglish);
        cbHindi = findViewById(R.id.cbHindi);
        btnSave = findViewById(R.id.btnSave);
        btnEdit = findViewById(R.id.btnEdit);
        progressBar = findViewById(R.id.progressBar);
        ivProfilePic = findViewById(R.id.ivProfilePic);
        ivEditProfilePic = findViewById(R.id.ivEditProfilePic);

        layoutFullName = findViewById(R.id.layoutFullName);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutQualification = findViewById(R.id.layoutQualification);
        layoutInstitution = findViewById(R.id.layoutInstitution);
        layoutWorkplace = findViewById(R.id.layoutWorkplace);
        layoutExperience = findViewById(R.id.layoutExperience);
        layoutCityState = findViewById(R.id.layoutCityState);
        layoutBarCouncil = findViewById(R.id.layoutBarCouncil);

        setupImmediateValidation();

        // Set up the specialization spinner
        String[] specializations = {"Criminal Law", "Family Law", "Corporate Law", "Intellectual Property", "Real Estate", "Tax Law", "Labor Law", "Immigration Law", "Environmental Law", "Other"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, specializations) {
            @Override
            public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                android.view.View view = super.getView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getResources().getColor(android.R.color.black));
                    ((TextView) view).setTextSize(16);
                }
                return view;
            }

            @Override
            public android.view.View getDropDownView(int position, android.view.View convertView, android.view.ViewGroup parent) {
                android.view.View view = super.getDropDownView(position, convertView, parent);
                if (view instanceof TextView) {
                    ((TextView) view).setTextColor(getResources().getColor(android.R.color.black));
                    ((TextView) view).setTextSize(16);
                    ((TextView) view).setPadding(16, 12, 16, 12);
                }
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecialization.setAdapter(adapter);

        ivEditProfilePic.setOnClickListener(v -> selectImageFromGallery());

        loadUserProfile();

        btnEdit.setOnClickListener(v -> toggleEditMode());
        btnSave.setOnClickListener(v -> saveChanges());

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.nav_profile);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_profile) return true;
            else if (id == R.id.nav_chats) {
                startActivity(new Intent(LegalAdvisorProfile.this, LegalAdvisorChatsActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void toggleEditMode() {
        isEditMode = !isEditMode;
        setFieldsEditable(isEditMode);
        if (isEditMode) {
            btnEdit.setText("Cancel");
            btnEdit.setBackgroundResource(android.R.color.holo_orange_dark);
            btnSave.setVisibility(View.VISIBLE);
            ivEditProfilePic.setVisibility(View.VISIBLE);
        } else {
            btnEdit.setText("Edit Profile");
            btnEdit.setBackgroundResource(android.R.color.holo_blue_dark);
            btnSave.setVisibility(View.GONE);
            ivEditProfilePic.setVisibility(View.GONE);
            selectedImageBitmap = null;
            selectedImageUri = null;
            if (documentId != null) loadUserProfile();
        }
    }

    private abstract class SimpleTextWatcher implements android.text.TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override
        public void afterTextChanged(android.text.Editable s) {}
    }


    private void setupImmediateValidation() {
        etName.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) layoutFullName.setError("Name cannot be empty");
                else if (!s.toString().matches("[a-zA-Z\\s]+")) layoutFullName.setError("Name cannot contain numbers");
                else layoutFullName.setError(null);
            }
        });

        etPhone.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) layoutPhone.setError("Phone cannot be empty");
                else if (!s.toString().matches("\\d{10}")) layoutPhone.setError("Enter valid 10-digit number");
                else layoutPhone.setError(null);
            }
        });

        etQualification.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutQualification.setError(s.toString().trim().isEmpty() ? "Qualification cannot be empty" : null);
            }
        });

        etInstitution.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutInstitution.setError(s.toString().trim().isEmpty() ? "Institution cannot be empty" : null);
            }
        });

        etWorkplace.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutWorkplace.setError(s.toString().trim().isEmpty() ? "Workplace cannot be empty" : null);
            }
        });

        etExperience.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutExperience.setError(s.toString().trim().isEmpty() ? "Experience cannot be empty" : null);
            }
        });

        etCityState.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutCityState.setError(s.toString().trim().isEmpty() ? "City/State cannot be empty" : null);
            }
        });

        etBarCouncilNumber.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layoutBarCouncil.setError(s.toString().trim().isEmpty() ? "Bar Council Number cannot be empty" : null);
            }
        });
    }


    private void loadUserProfile() {
        progressBar.setVisibility(View.VISIBLE);
        String advisorId = getIntent().getStringExtra("advisorId");

        if (advisorId != null && !advisorId.isEmpty()) {
            db.collection("legal_advisors").document(advisorId)
                    .get()
                    .addOnSuccessListener(doc -> {
                        progressBar.setVisibility(View.GONE);
                        if (doc.exists()) {
                            documentId = doc.getId();
                            tvEmail.setText(doc.getString("email"));
                            setFieldsEditable(auth.getCurrentUser() != null && doc.getString("email").equals(auth.getCurrentUser().getEmail()) && isEditMode);
                            populateUIWithData(doc);
                        } else {
                            Toast.makeText(this, "Profile not found.", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        finish();
                    });
        } else {
            if (auth.getCurrentUser() != null) {
                String userId = auth.getCurrentUser().getUid();
                db.collection("legal_advisors").document(userId)
                        .get()
                        .addOnSuccessListener(doc -> {
                            progressBar.setVisibility(View.GONE);
                            if (doc.exists()) {
                                documentId = doc.getId();
                                tvEmail.setText(auth.getCurrentUser().getEmail());
                                setFieldsEditable(isEditMode);
                                populateUIWithData(doc);
                            } else {
                                documentId = null;
                                tvEmail.setText(auth.getCurrentUser().getEmail());
                                setFieldsEditable(isEditMode);
                                Toast.makeText(this, "Please complete your profile information", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .addOnFailureListener(e -> {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(this, "Failed to load profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            finish();
                        });
            } else {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "You must be logged in to view your profile", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void saveChanges() {
        String fullName = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String qualification = etQualification.getText().toString().trim();
        String institution = etInstitution.getText().toString().trim();
        String workplace = etWorkplace.getText().toString().trim();
        String experience = etExperience.getText().toString().trim();
        String cityState = etCityState.getText().toString().trim();
        String barCouncilNumber = etBarCouncilNumber.getText().toString().trim();
        String specialization = spinnerSpecialization.getSelectedItem() != null ? spinnerSpecialization.getSelectedItem().toString() : "";
        List<String> languages = new ArrayList<>();
        if (cbTamil.isChecked()) languages.add("Tamil");
        if (cbEnglish.isChecked()) languages.add("English");
        if (cbHindi.isChecked()) languages.add("Hindi");

        if (fullName.isEmpty()) { Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (!fullName.matches("[a-zA-Z\\s]+")) { Toast.makeText(this, "Name cannot contain numbers", Toast.LENGTH_SHORT).show(); return; }
        if (phone.isEmpty()) { Toast.makeText(this, "Phone cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (qualification.isEmpty()) { Toast.makeText(this, "Qualification cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (institution.isEmpty()) { Toast.makeText(this, "Institution cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (workplace.isEmpty()) { Toast.makeText(this, "Workplace cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (experience.isEmpty()) { Toast.makeText(this, "Experience cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (cityState.isEmpty()) { Toast.makeText(this, "City/State cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (barCouncilNumber.isEmpty()) { Toast.makeText(this, "Bar Council Number cannot be empty", Toast.LENGTH_SHORT).show(); return; }
        if (languages.isEmpty()) { Toast.makeText(this, "Select at least one language", Toast.LENGTH_SHORT).show(); return; }

        progressBar.setVisibility(View.VISIBLE);
        String profilePicUrl = (selectedImageBitmap != null && selectedImageUri != null) ? selectedImageUri : null;

        if (documentId == null) createProfileData(fullName, tvEmail.getText().toString().trim(), phone, qualification, institution, workplace, experience, specialization, cityState, barCouncilNumber, languages, profilePicUrl);
        else updateProfileData(fullName, phone, qualification, institution, workplace, experience, specialization, cityState, barCouncilNumber, languages, profilePicUrl);
    }

    private void createProfileData(String fullName, String email, String phone, String qualification, String institution, String workplace, String experience, String specialization, String cityState, String barCouncilNumber, List<String> languages, String profilePicUrl) {
        progressBar.setVisibility(View.VISIBLE);
        Map<String, Object> advisorData = new HashMap<>();
        advisorData.put("fullName", fullName);
        advisorData.put("email", email);
        advisorData.put("phone", phone);
        advisorData.put("qualification", qualification);
        advisorData.put("institution", institution);
        advisorData.put("workplace", workplace);
        advisorData.put("experience", experience);
        advisorData.put("specialization", specialization);
        advisorData.put("cityState", cityState);
        advisorData.put("barCouncilNumber", barCouncilNumber);
        advisorData.put("languages", languages);
        advisorData.put("verified", false);
        advisorData.put("timestamp", com.google.firebase.Timestamp.now());
        if (profilePicUrl != null) advisorData.put("profilePicUrl", profilePicUrl);

        String userId = auth.getCurrentUser().getUid();
        db.collection("legal_advisors").document(userId)
                .set(advisorData)
                .addOnSuccessListener(aVoid -> {
                    documentId = userId;
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Profile created successfully", Toast.LENGTH_SHORT).show();
                    selectedImageBitmap = null;
                    selectedImageUri = null;
                    toggleEditMode();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to create profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateProfileData(String fullName, String phone, String qualification, String institution, String workplace, String experience, String specialization, String cityState, String barCouncilNumber, List<String> languages, String profilePicUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone);
        updates.put("qualification", qualification);
        updates.put("institution", institution);
        updates.put("workplace", workplace);
        updates.put("experience", experience);
        updates.put("specialization", specialization);
        updates.put("cityState", cityState);
        updates.put("barCouncilNumber", barCouncilNumber);
        updates.put("languages", languages);
        if (profilePicUrl != null) updates.put("profilePicUrl", profilePicUrl);

        db.collection("legal_advisors").document(documentId)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    selectedImageBitmap = null;
                    selectedImageUri = null;
                    toggleEditMode();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setFieldsEditable(boolean editable) {
        etName.setEnabled(editable);
        etPhone.setEnabled(editable);
        etQualification.setEnabled(editable);
        etInstitution.setEnabled(editable);
        etWorkplace.setEnabled(editable);
        etExperience.setEnabled(editable);
        etCityState.setEnabled(editable);
        etBarCouncilNumber.setEnabled(editable);
        spinnerSpecialization.setEnabled(editable);
        cbTamil.setEnabled(editable);
        cbEnglish.setEnabled(editable);
        cbHindi.setEnabled(editable);
        tvEmail.setEnabled(false);
    }

    private void selectImageFromGallery() {
        String permission = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU
                ? "android.permission.READ_MEDIA_IMAGES" : Manifest.permission.READ_EXTERNAL_STORAGE;
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_REQUEST_CODE);
        } else openGallery();
    }

    private void openGallery() {
        startActivityForResult(new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI), PICK_IMAGE_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults); // Call super first
        if (requestCode == PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) openGallery();
        else Toast.makeText(this, "Gallery permission is required.", Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                try {
                    InputStream inputStream = getContentResolver().openInputStream(imageUri);
                    selectedImageBitmap = BitmapFactory.decodeStream(inputStream);
                    selectedImageUri = imageUri.toString();
                    if (selectedImageBitmap != null) ivProfilePic.setImageBitmap(selectedImageBitmap);
                } catch (IOException e) { e.printStackTrace(); }
            }
        }
    }

    private void populateUIWithData(DocumentSnapshot doc) {
        String fullName = doc.getString("fullName");
        etName.setText(fullName);
        etPhone.setText(doc.getString("phone"));
        etQualification.setText(doc.getString("qualification"));
        etInstitution.setText(doc.getString("institution"));
        etWorkplace.setText(doc.getString("workplace"));
        etExperience.setText(doc.getString("experience"));
        etCityState.setText(doc.getString("cityState"));
        etBarCouncilNumber.setText(doc.getString("barCouncilNumber"));

        String specialization = doc.getString("specialization");
        if (specialization != null) {
            for (int i = 0; i < spinnerSpecialization.getAdapter().getCount(); i++) {
                if (spinnerSpecialization.getAdapter().getItem(i).toString().equals(specialization)) {
                    spinnerSpecialization.setSelection(i);
                    break;
                }
            }
        }

        List<String> languages = (List<String>) doc.get("languages");
        if (languages != null) {
            cbTamil.setChecked(languages.contains("Tamil"));
            cbEnglish.setChecked(languages.contains("English"));
            cbHindi.setChecked(languages.contains("Hindi"));
        }

        String profilePicUrl = doc.getString("profilePicUrl");
        if (profilePicUrl != null && !profilePicUrl.isEmpty()) loadProfilePicture(profilePicUrl, fullName);
        else if (fullName != null && !fullName.isEmpty()) ivProfilePic.setImageBitmap(createLetterBitmap(Character.toUpperCase(fullName.charAt(0)), fullName));
        else ivProfilePic.setImageResource(R.drawable.ic_person);
    }

    private void loadProfilePicture(String imageUriString, String fullName) {
        try {
            Uri imageUri = Uri.parse(imageUriString);
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap != null) ivProfilePic.setImageBitmap(bitmap);
            else ivProfilePic.setImageBitmap(createLetterBitmap(Character.toUpperCase(fullName.charAt(0)), fullName));
        } catch (Exception e) {
            if (fullName != null && !fullName.isEmpty()) ivProfilePic.setImageBitmap(createLetterBitmap(Character.toUpperCase(fullName.charAt(0)), fullName));
            else ivProfilePic.setImageResource(R.drawable.ic_person);
        }
    }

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


