package com.example.pocketlaw;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout layoutName, layoutPhone, layoutEmail, layoutPassword, layoutConfirmPassword;
    private TextInputEditText etName, etPhone, etEmail, etPassword, etConfirmPassword;
    private TextView tvLoginLink;
    private Button btnRegister;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();

        layoutName = findViewById(R.id.layoutName);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirmPassword = findViewById(R.id.layoutConfirmPassword);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);

        // Validation listeners
        setupValidation(etName, layoutName);
        setupValidation(etPhone, layoutPhone);
        setupValidation(etEmail, layoutEmail);
        setupValidation(etPassword, layoutPassword);
        setupValidation(etConfirmPassword, layoutConfirmPassword);

        // Scroll to password fields when focused
        etPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) layoutPassword.post(() -> layoutPassword.getParent().requestChildFocus(layoutPassword, layoutPassword));
        });
        etConfirmPassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) layoutConfirmPassword.post(() -> layoutConfirmPassword.getParent().requestChildFocus(layoutConfirmPassword, layoutConfirmPassword));
        });

        // Login link
        tvLoginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            String userType = getIntent().getStringExtra("userType");
            if (userType != null) intent.putExtra("userType", userType);
            startActivity(intent);
        });

        // Register button
        btnRegister.setOnClickListener(v -> {
            if (validateAllFields()) registerUser();
        });
    }

    private void setupValidation(TextInputEditText editText, TextInputLayout layout) {
        editText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) validateField(editText, layout);
        });

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Real-time validation while typing
                if (layout == layoutPassword) {
                    String password = s.toString();
                    if (!isValidPassword(password)) {
                        layout.setError("Password must have uppercase, lowercase, digit & special character, min 6 chars");
                    } else {
                        layout.setError(null);
                    }
                } else if (layout == layoutConfirmPassword) {
                    String confirmPassword = s.toString();
                    String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
                    if (!confirmPassword.equals(password)) {
                        layout.setError("Passwords do not match");
                    } else {
                        layout.setError(null);
                    }
                } else {
                    layout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }


    private boolean validateField(TextInputEditText editText, TextInputLayout layout) {
        String input = editText.getText() != null ? editText.getText().toString().trim() : "";

        if (layout == layoutName) {
            if (input.isEmpty()) {
                layout.setError("Full name is required");
                return false;
            } else if (!input.matches("[a-zA-Z\\s]+")) {
                layout.setError("Full name cannot contain numbers or special characters");
                return false;
            }
        } else if (layout == layoutPhone) {
            if (input.isEmpty()) {
                layout.setError("Phone number is required");
                return false;
            } else if (!input.matches("[6-9][0-9]{9}")) {
                layout.setError("Enter a valid 10-digit Indian phone number");
                return false;
            }
        } else if (layout == layoutEmail) {
            if (input.isEmpty()) {
                layout.setError("Email is required");
                return false;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(input).matches()) {
                layout.setError("Enter a valid email");
                return false;
            }
        } else if (layout == layoutPassword) {
            if (input.isEmpty()) {
                layout.setError("Password cannot be empty");
                return false;
            } else if (input.length() < 6) {
                layout.setError("Password must be at least 6 characters");
                return false;
            } else if (!isValidPassword(input)) {
                layout.setError("Password must contain uppercase, lowercase, digit & special character");
                return false;
            }
        } else if (layout == layoutConfirmPassword) {
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";
            if (input.isEmpty()) {
                layout.setError("Please confirm your password");
                return false;
            } else if (!input.equals(password)) {
                layout.setError("Passwords do not match");
                return false;
            }
        }

        layout.setError(null);
        return true;
    }

    private boolean validateAllFields() {
        return validateField(etName, layoutName)
                && validateField(etPhone, layoutPhone)
                && validateField(etEmail, layoutEmail)
                && validateField(etPassword, layoutPassword)
                && validateField(etConfirmPassword, layoutConfirmPassword);
    }

    private boolean isValidPassword(String password) {
        // Password must contain at least one lowercase, one uppercase, one digit, one special character, and minimum 6 characters
        String passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$";
        return Pattern.compile(passwordPattern).matcher(password).matches();
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        btnRegister.setEnabled(false);
        btnRegister.setText("Registering...");

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("Create Account");

                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("userId", userId);
                        userMap.put("fullName", name);
                        userMap.put("phone", phone);
                        userMap.put("email", email);
                        userMap.put("timestamp", System.currentTimeMillis());

                        FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(userId)
                                .set(userMap)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                    intent.putExtra("userType", "user");
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(RegisterActivity.this, "Failed to save user: " + e.getMessage(), Toast.LENGTH_LONG).show());
                    } else {
                        Toast.makeText(RegisterActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
