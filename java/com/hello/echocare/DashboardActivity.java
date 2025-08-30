package com.hello.echocare;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private TextView resultsTextView;
    private TextView userEmailTextView;  // Add this line
    private Button clearHistoryButton;
    private DatabaseReference databaseRef;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        resultsTextView = findViewById(R.id.results_text);
        userEmailTextView = findViewById(R.id.user_email_text);  // Initialize the new TextView
        clearHistoryButton = findViewById(R.id.clear_history_button);


        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            // Display user email
            userEmailTextView.setText(user.getEmail());

            databaseRef = FirebaseDatabase.getInstance().getReference("users").child(user.getUid()).child("testHistory");
        }

        // Display full test history
        displayResults();

        clearHistoryButton.setOnClickListener(v -> showClearHistoryConfirmation());
    }

    private void displayResults() {
        if (databaseRef == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Listen for data changes in the database
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder stringBuilder = new StringBuilder();

                if (!snapshot.hasChildren()) {
                    resultsTextView.setText("No test history available.");
                    return;
                }

                // Loop through all test results and append to StringBuilder
                for (DataSnapshot testSnapshot : snapshot.getChildren()) {
                    String testType = testSnapshot.child("testType").getValue(String.class);
                    Integer heardCount = testSnapshot.child("heardCount").getValue(Integer.class);
                    Integer notHeardCount = testSnapshot.child("notHeardCount").getValue(Integer.class);
                    Integer finalDecibel = testSnapshot.child("finalDecibel").getValue(Integer.class);
                    Long date = testSnapshot.child("date").getValue(Long.class);

                    // Check for null values before appending
                    if (heardCount != null && notHeardCount != null && finalDecibel != null && date != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                        String formattedDate = sdf.format(new Date(date));

                        // Formatting for display
                        stringBuilder.append("Test Type: ").append(testType).append("\n")
                                .append("Heard Count: ").append(heardCount).append("\n")
                                .append("Not Heard Count: ").append(notHeardCount).append("\n")
                                .append("Final Decibel: ").append(finalDecibel).append("\n")
                                .append("Date: ").append(formattedDate).append("\n\n");
                    }
                }

                // Set text to TextView
                resultsTextView.setText(stringBuilder.toString());
                Log.d("DashboardActivity", "Data loaded successfully");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DashboardActivity.this, "Failed to load results", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showClearHistoryConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Are you sure you want to clear the history?")
                .setPositiveButton(android.R.string.yes, (dialog, which) -> clearHistory())
                .setNegativeButton(android.R.string.no, null)
                .show();
    }

    private void clearHistory() {
        if (databaseRef == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        // Remove all test history data
        databaseRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "History cleared.", Toast.LENGTH_SHORT).show();
                resultsTextView.setText(""); // Clear displayed results
            } else {
                Toast.makeText(this, "Error clearing history.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveTestResult(String testType, int heardCount, int notHeardCount, int finalDecibel) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = user.getUid();
        DatabaseReference testHistoryRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("testHistory");

        // Create a unique ID for each test entry
        String testId = testHistoryRef.push().getKey();

        // Prepare the test result data
        Map<String, Object> testResult = new HashMap<>();
        testResult.put("testType", testType);
        testResult.put("heardCount", heardCount);
        testResult.put("notHeardCount", notHeardCount);
        testResult.put("finalDecibel", finalDecibel);
        testResult.put("date", System.currentTimeMillis());

        if (testId != null) {
            // Store the test result in Firebase
            testHistoryRef.child(testId).setValue(testResult).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Test result saved successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to save test result", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
