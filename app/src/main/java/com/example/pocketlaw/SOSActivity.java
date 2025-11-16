package com.example.pocketlaw;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import android.location.Location;

public class SOSActivity extends AppCompatActivity {

    private static final int PERMISSIONS_REQUEST_SEND_SMS = 100;
    private static final int PERMISSIONS_REQUEST_CALL_PHONE = 101;
    private static final int PERMISSIONS_REQUEST_LOCATION = 102;

    private FusedLocationProviderClient fusedLocationClient;

    private Button btnSOS;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    private String emergency1, emergency2, emergency3, sosMessage;

    private String[] emergencyNumbers;
    private int callIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sos);

        btnSOS = findViewById(R.id.btnSOS);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Load pulse animation
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        btnSOS.startAnimation(pulse);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = mAuth.getCurrentUser().getUid();

        // Load emergency contacts and SOS message
        loadSOSDetails();

        btnSOS.setOnClickListener(v -> {
            if (checkPermissions()) {
                if ((emergency1 != null && !emergency1.isEmpty()) ||
                        (emergency2 != null && !emergency2.isEmpty()) ||
                        (emergency3 != null && !emergency3.isEmpty())) {
                    sendSOS();
                } else {
                    Toast.makeText(this, "Emergency contacts not found!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean checkPermissions() {
        boolean smsPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
        boolean callPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED;
        boolean locationPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (!smsPermission) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, PERMISSIONS_REQUEST_SEND_SMS);
            return false;
        }

        if (!callPermission) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, PERMISSIONS_REQUEST_CALL_PHONE);
            return false;
        }

        if (!locationPermission) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSIONS_REQUEST_LOCATION);
            return false;
        }

        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQUEST_SEND_SMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS permission granted. Click SOS again.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS permission denied. Cannot send SMS.", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PERMISSIONS_REQUEST_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Call permission granted. Click SOS again.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Call permission denied. Cannot make calls.", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == PERMISSIONS_REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted. Click SOS again.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission denied. Location won't be sent.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadSOSDetails() {
        DocumentReference docRef = db.collection("users").document(userId);
        docRef.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                emergency1 = doc.getString("emergency1");
                emergency2 = doc.getString("emergency2");
                emergency3 = doc.getString("emergency3");
                sosMessage = doc.getString("sosMessage");
            }
        }).addOnFailureListener(e ->
                Toast.makeText(SOSActivity.this, "Failed to load emergency contacts", Toast.LENGTH_SHORT).show()
        );
    }

    private void sendSOS() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission missing!", Toast.LENGTH_SHORT).show();
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            String locationLink = "";
            if (location != null) {
                double lat = location.getLatitude();
                double lon = location.getLongitude();
                locationLink = "\nMy Location: https://www.openstreetmap.org/?mlat=" + lat + "&mlon=" + lon + "&zoom=15";
            } else {
                locationLink = "\nLocation unavailable.";
            }

            String finalMessage = sosMessage + locationLink;

            // Send SMS to all contacts
            try {
                SmsManager smsManager = SmsManager.getDefault();
                if (emergency1 != null && !emergency1.isEmpty()) smsManager.sendTextMessage(emergency1, null, finalMessage, null, null);
                if (emergency2 != null && !emergency2.isEmpty()) smsManager.sendTextMessage(emergency2, null, finalMessage, null, null);
                if (emergency3 != null && !emergency3.isEmpty()) smsManager.sendTextMessage(emergency3, null, finalMessage, null, null);
            } catch (Exception e) {
                Toast.makeText(this, "SMS sending failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }

            // Initialize emergency numbers
            emergencyNumbers = new String[]{emergency1, emergency2, emergency3};
            callIndex = 0;

            // First call automatic
            if (emergencyNumbers[callIndex] != null && !emergencyNumbers[callIndex].isEmpty()) {
                makeCall(emergencyNumbers[callIndex]);
                callIndex++;
            }

            Toast.makeText(this, "SOS Alert Sent with Location!", Toast.LENGTH_LONG).show();
        });
    }

    private void promptNextCall() {
        // Skip empty numbers
        while (callIndex < emergencyNumbers.length && (emergencyNumbers[callIndex] == null || emergencyNumbers[callIndex].isEmpty())) {
            callIndex++;
        }

        if (callIndex >= emergencyNumbers.length) return; // All done

        String number = emergencyNumbers[callIndex];

        new AlertDialog.Builder(this)
                .setTitle("Call Emergency Contact")
                .setMessage("Do you want to call " + number + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    makeCall(number);
                    callIndex++;
                    Toast.makeText(this, "Return to app after call to continue.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", (dialog, which) -> {
                    callIndex++;
                    promptNextCall(); // Ask next
                })
                .setCancelable(false)
                .show();
    }

    private void makeCall(String number) {
        if (number == null || number.isEmpty()) return;
        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + number));
            startActivity(callIntent);

            // After call ends, prompt next call if there are more numbers
            new Thread(() -> {
                try {
                    Thread.sleep(1000); // slight delay to ensure call starts
                    runOnUiThread(this::promptNextCall);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            Toast.makeText(this, "Failed to call " + number, Toast.LENGTH_SHORT).show();
            // If call fails, still prompt next
            promptNextCall();
        }
    }
}
