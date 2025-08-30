package com.hello.echocare;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ResultActivity extends AppCompatActivity {

    private TextView resultsTextView, recommendationsTextView;
    private Button saveResultsButton, backButton;
    private int heardCount = 0;
    private int notHeardCount = 0;
    private int finalDecibel = 0;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_results);

        resultsTextView = findViewById(R.id.resultsTextView);
        recommendationsTextView = findViewById(R.id.recommendationsTextView);
        saveResultsButton = findViewById(R.id.save_results_button);
        backButton = findViewById(R.id.back_button);

        // Get data from Intent
        heardCount = getIntent().getIntExtra("heardCount", 0);  // Use class-level variable
        notHeardCount = getIntent().getIntExtra("notHeardCount", 0);  // Use class-level variable
        finalDecibel = getIntent().getIntExtra("finalDecibelLevel", 0);  // Use class-level variable

        // Display results
        String resultsText = "Heard Count: " + heardCount + "\n" +
                "Not Heard Count: " + notHeardCount + "\n" +
                "Final Decibel Level: " + finalDecibel + " dB";
        resultsTextView.setText(resultsText);

        // Provide recommendations based on the final decibel level
        String recommendationsText = getRecommendations(finalDecibel);
        recommendationsTextView.setText(recommendationsText);

        // Save results on button click
        saveResultsButton.setOnClickListener(v -> {
            saveResults(heardCount, notHeardCount, finalDecibel); // Correctly save using current values
            saveTestResult("Audiometry", heardCount, notHeardCount, finalDecibel); // Save to Firebase as well
        });

        // Back button click listener
        backButton.setOnClickListener(v -> navigateToHearingTestActivity());
    }

    private String getRecommendations(int decibelLevel) {
        if (decibelLevel <= 10) {
            return "You have a good hearing sensitivity. If you have concerns, please consult a professional.";
        } else if (decibelLevel <= 20) {
            return "Your hearing might be slightly reduced. It is advisable to consult a hearing specialist for further evaluation.";
        } else if (decibelLevel <= 30) {
            return "Your hearing may be impaired. Please consider visiting a hearing specialist for a detailed assessment.";
        } else {
            return "Your hearing sensitivity is significantly reduced. Consult a hearing specialist as soon as possible.";
        }
    }

    private void saveResults(int heardCount, int notHeardCount, int finalDecibelLevel) {
        String fileName = "audiometry_test_history.txt";
        String result = String.format("Heard Count: %d, Not Heard Count: %d, Final Decibel Level: %d dB\n", heardCount, notHeardCount, finalDecibelLevel);

        try (FileOutputStream fos = openFileOutput(fileName, Context.MODE_APPEND)) {
            fos.write(result.getBytes());
            Toast.makeText(this, "Results saved to history.", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving results.", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToHearingTestActivity() {
        Intent intent = new Intent(this, HearingTestActivity.class);
        startActivity(intent);
        finish(); // Optionally finish ResultActivity to prevent going back to it
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateToHearingTestActivity();
    }

    private void saveTestResult(String testType, int heardCount, int notHeardCount, int finalDecibel) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = user.getUid();
        DatabaseReference databaseRef = FirebaseDatabase.getInstance().getReference("users").child(userId).child("testHistory");

        // Create a unique ID for each test entry
        String testId = databaseRef.push().getKey();

        // Prepare the test result data
        Map<String, Object> testResult = new HashMap<>();
        testResult.put("testType", testType);
        testResult.put("heardCount", heardCount);
        testResult.put("notHeardCount", notHeardCount);
        testResult.put("finalDecibel", finalDecibel);
        testResult.put("date", System.currentTimeMillis());

        if (testId != null) {
            // Store the test result in Firebase
            databaseRef.child(testId).setValue(testResult).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Test result saved successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to save test result", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
