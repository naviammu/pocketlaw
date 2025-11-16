package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class LegalAdvisorRegisterActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etEmail, etPhone, etQualification,
            etInstitution, etWorkplace, etExperience, etCityState,
            etBarCouncilNumber, etPassword;

    private TextInputLayout layoutFullName, layoutEmail, layoutPhone,
            layoutQualification, layoutInstitution, layoutWorkplace,
            layoutExperience, layoutCityState, layoutBarCouncil, layoutPassword;

    private Spinner spinnerSpecialization;
    private CheckBox cbTamil, cbEnglish, cbHindi;
    private Button btnRegister;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_legal_advisor_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupSpecializationSpinner();
        setupTextWatchers();
        setupRegisterClick();
    }

    private void initializeViews() {
        layoutFullName = findViewById(R.id.layoutFullName);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutQualification = findViewById(R.id.layoutQualification);
        layoutInstitution = findViewById(R.id.layoutInstitution);
        layoutWorkplace = findViewById(R.id.layoutWorkplace);
        layoutExperience = findViewById(R.id.layoutExperience);
        layoutCityState = findViewById(R.id.layoutCityState);
        layoutBarCouncil = findViewById(R.id.layoutBarCouncil);
        layoutPassword = findViewById(R.id.layoutPassword);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etQualification = findViewById(R.id.etQualification);
        etInstitution = findViewById(R.id.etInstitution);
        etWorkplace = findViewById(R.id.etWorkplace);
        etExperience = findViewById(R.id.etExperience);
        etCityState = findViewById(R.id.etCityState);
        etBarCouncilNumber = findViewById(R.id.etBarCouncilNumber);
        etPassword = findViewById(R.id.etPassword);

        spinnerSpecialization = findViewById(R.id.spinnerSpecialization);
        cbTamil = findViewById(R.id.cbTamil);
        cbEnglish = findViewById(R.id.cbEnglish);
        cbHindi = findViewById(R.id.cbHindi);
        btnRegister = findViewById(R.id.btnRegister);
    }

    private void setupSpecializationSpinner() {
        String[] specializations = {
                "Family Law",
                "Cybercrime",
                "Harassment or Abuse",
                "Property Dispute",
                "Employment / Workplace Issues",
                "Criminal Law",
                "Student Rights",
                "Others"
        };
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, specializations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecialization.setAdapter(adapter);
    }

    private void setupTextWatchers() {
        addTextWatcher(etFullName, layoutFullName, s -> {
            if (s.isEmpty()) return "Full Name is required";
            if (!s.matches("[a-zA-Z\\s]+")) return "Full name cannot contain numbers or special characters";
            return null;
        });

        addTextWatcher(etEmail, layoutEmail, s -> {
            if (s.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(s).matches())
                return "Valid Email is required";
            return null;
        });

        addTextWatcher(etPhone, layoutPhone, s -> {
            if (s.isEmpty() || !s.matches("[6-9][0-9]{9}"))
                return "Enter valid 10-digit Indian phone number";
            return null;
        });

        addTextWatcher(etQualification, layoutQualification, s -> {
            if (s.isEmpty()) return "Qualification is required";
            return null;
        });

        addTextWatcher(etInstitution, layoutInstitution, s -> {
            if (s.isEmpty()) return "Institution is required";
            return null;
        });

        addTextWatcher(etWorkplace, layoutWorkplace, s -> {
            if (s.isEmpty()) return "Workplace is required";
            return null;
        });

        addTextWatcher(etExperience, layoutExperience, s -> {
            if (s.isEmpty()) return "Experience is required";
            return null;
        });

        addTextWatcher(etCityState, layoutCityState, s -> {
            if (s.isEmpty()) return "City/State is required";
            return null;
        });

        addTextWatcher(etBarCouncilNumber, layoutBarCouncil, s -> {
            String regex = "^(TN|DL|MH)/\\d{1,5}/\\d{4}$";
            if (s.isEmpty()) return "Bar Council Number is required";
            if (!s.matches(regex)) return "Format: StateCode/RegNumber/Year";
            return null;
        });

        addTextWatcher(etPassword, layoutPassword, s -> {
            if (s.isEmpty()) return "Password cannot be empty";
            if (s.length() < 6 || !isValidPassword(s))
                return "Password must contain uppercase, lowercase, digit & special char";
            return null;
        });
    }

    private void addTextWatcher(TextInputEditText editText, TextInputLayout layout, ValidationFunction validator) {
        editText.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
                String error = validator.validate(s.toString().trim());
                layout.setError(error);
            }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
    }

    interface ValidationFunction {
        String validate(String input);
    }

    private boolean isValidPassword(String password) {
        String pattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$";
        return Pattern.compile(pattern).matcher(password).matches();
    }

    private void setupRegisterClick() {
        btnRegister.setOnClickListener(v -> {
            List<String> languages = new ArrayList<>();
            if (cbTamil.isChecked()) languages.add("Tamil");
            if (cbEnglish.isChecked()) languages.add("English");
            if (cbHindi.isChecked()) languages.add("Hindi");

            // Check errors
            if (layoutFullName.getError() != null || layoutEmail.getError() != null ||
                    layoutPhone.getError() != null || layoutQualification.getError() != null ||
                    layoutInstitution.getError() != null || layoutWorkplace.getError() != null ||
                    layoutExperience.getError() != null || layoutCityState.getError() != null ||
                    layoutBarCouncil.getError() != null || layoutPassword.getError() != null ||
                    languages.isEmpty()) {
                Toast.makeText(this, "Please fix errors and select at least one language", Toast.LENGTH_SHORT).show();
                return;
            }

            btnRegister.setEnabled(false);
            btnRegister.setText("Registering...");

            String fullName = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String qualification = etQualification.getText().toString().trim();
            String institution = etInstitution.getText().toString().trim();
            String workplace = etWorkplace.getText().toString().trim();
            String experience = etExperience.getText().toString().trim();
            String cityState = etCityState.getText().toString().trim();
            String barCouncilNumber = etBarCouncilNumber.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String specialization = spinnerSpecialization.getSelectedItem().toString();

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String userId = mAuth.getCurrentUser().getUid();
                            saveDataToFirestore(userId, fullName, email, phone, qualification,
                                    institution, workplace, experience, specialization,
                                    cityState, barCouncilNumber, languages);
                        } else {
                            btnRegister.setEnabled(true);
                            btnRegister.setText("Register");
                            Toast.makeText(this, "Registration failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private void saveDataToFirestore(String userId, String fullName, String email, String phone,
                                     String qualification, String institution, String workplace,
                                     String experience, String specialization, String cityState,
                                     String barCouncilNumber, List<String> languages) {

        Map<String, Object> advisorData = new HashMap<>();
        advisorData.put("userId", userId);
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
        advisorData.put("status", "pending");
        advisorData.put("timestamp", System.currentTimeMillis());

        db.collection("legal_advisors").document(userId)
                .set(advisorData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Registered successfully. Awaiting admin verification.",
                            Toast.LENGTH_LONG).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("Register");
                    Toast.makeText(this, "Failed to save data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}

