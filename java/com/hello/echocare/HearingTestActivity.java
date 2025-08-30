package com.hello.echocare;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.app.AlertDialog;

public class HearingTestActivity extends AppCompatActivity {

    private AudioTrack audioTrack;
    private AudioManager audioManager;
    private TextView decibelLevelTextView;
    private Button heardButton, notHeardButton, toggleThemeButton;

    private int currentDecibel = 70; // Starting decibel level
    private int maxDecibel = 100;
    private int minDecibel = 0;
    private int stepSize = 1;
    private int stepCount = 5;
    private int heardCount = 0;
    private int notHeardCount = 0;
    private int notHeardCounter = 0; // Counter to track consecutive "Not Heard" presses
    private boolean headphonesConnected = false;
    private final double frequency = 1000; // Frequency in Hz

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply the theme before setting the content view
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean isDarkMode = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hearing_test);


        // Display the values in TextViews (assuming you have TextViews to display them)
        TextView heardCountTextView = findViewById(R.id.heardButton);
        TextView notHeardCountTextView = findViewById(R.id.notHeardButton);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        // Find UI elements
        decibelLevelTextView = findViewById(R.id.decibelLevelTextView);
        heardButton = findViewById(R.id.heardButton);
        notHeardButton = findViewById(R.id.notHeardButton);
        toggleThemeButton = findViewById(R.id.toggleThemeButton); // Find the toggle theme button

        // Initialize navigation buttons
        View dashboardButton = findViewById(R.id.dashboardButton);
        View educationalContentButton = findViewById(R.id.educationalContentButton);
        View gameButton = findViewById(R.id.gameButton);
        View audiometryTestButton = findViewById(R.id.audiometryTestButton);
        View schoolIntegrationButton = findViewById(R.id.schoolIntegrationButton);

        // Check if headphones are connected
        headphonesConnected = checkHeadphones();
        if (!headphonesConnected) {
            decibelLevelTextView.setText("Please connect headphones to continue.");
            heardButton.setEnabled(false);
            notHeardButton.setEnabled(false);
            return;
        } else {
            heardButton.setEnabled(true);
            notHeardButton.setEnabled(true);
        }

        // Set initial text and start test
        decibelLevelTextView.setText("Current Decibel Level: " + currentDecibel + " dB");
        playSoundAtCurrentDecibel(); // Play initial sound

        // Button click listeners
        heardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onHeardPressed();
            }
        });

        notHeardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onNotHeardPressed();
            }
        });

        toggleThemeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showThemeSelectionDialog();
            }
        });

        // Set up navigation button listeners
        dashboardButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HearingTestActivity.this, DashboardActivity.class);
                startActivity(intent);
            }
        });

        educationalContentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HearingTestActivity.this, EducationalContentActivity.class);
                startActivity(intent);
            }
        });

        gameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HearingTestActivity.this, GameActivity.class);
                startActivity(intent);
            }
        });

        audiometryTestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HearingTestActivity.this, AudiometryActivity.class);
                startActivity(intent);
            }
        });

        schoolIntegrationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HearingTestActivity.this, SchoolIntegrationActivity.class);
                startActivity(intent);
            }
        });
    }

    private void showThemeSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Theme");
        builder.setMessage("Would you like to switch to dark mode?");

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Switch to dark mode
                applyTheme(true);
            }
        });

        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Switch to light mode
                applyTheme(false);
            }
        });

        builder.show();
    }

    private void applyTheme(boolean isDarkMode) {
        AppCompatDelegate.setDefaultNightMode(isDarkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        saveThemePreference(isDarkMode);
        recreate(); // Recreate the activity to apply the new theme
    }

    private void saveThemePreference(boolean darkMode) {
        SharedPreferences preferences = getSharedPreferences("settings", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("dark_mode", darkMode);
        editor.apply();
    }

    public void onHeardPressed() {
        notHeardCounter = 0;  // Reset the counter
        heardCount++; // Increment the count of heard levels

        updateHeardAndNotHeardCount();

        int targetDecibel = 20; // Target value to set abruptly
        if (currentDecibel > targetDecibel) {
            currentDecibel = targetDecibel; // Set the decibel level to the target value
            updateDecibelLevel(); // Update the UI with the new decibel level
            playSoundAtCurrentDecibel(); // Play the sound at the new decibel level
        } else {
            // If decibel level is already at or below the target, proceed to the next action
            if (currentDecibel > minDecibel) {
                currentDecibel -= stepCount; // Decrease the decibel level gradually if above the minimum
                updateDecibelLevel(); // Update the UI with the new decibel level
                playSoundAtCurrentDecibel(); // Play the sound at the new decibel level
            } else {
                endTest(); // If min decibel reached, end the test
            }
        }
    }

    private void playSoundAtCurrentDecibel() {
        int sampleRate = 44100; // Sample rate in Hz
        int bufferSize = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC, sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize, AudioTrack.MODE_STREAM);

        short[] soundData = new short[bufferSize];
        for (int i = 0; i < soundData.length; i++) {
            soundData[i] = (short) (Math.sin(2 * Math.PI * frequency * i / sampleRate) * Short.MAX_VALUE * (currentDecibel / 100.0));
        }

        audioTrack.play();
        audioTrack.write(soundData, 0, soundData.length);
    }

    public void onNotHeardPressed() {

        notHeardCount++; // Increment total count of "Not Heard"
        notHeardCounter++; // Increment the counter for consecutive "Not Heard" presses
        updateHeardAndNotHeardCount();
        if (notHeardCounter >= 3) {
            // Terminate the test after three consecutive "Not Heard" presses
            endTest();
        } else {
            // Increase the decibel level if not heard
            if (currentDecibel < maxDecibel) {
                currentDecibel += stepSize;
                updateDecibelLevel();
                playSoundAtCurrentDecibel();
            }
        }
    }

    private void updateHeardAndNotHeardCount() {
        TextView heardCountTextView = findViewById(R.id.heardButton);
        TextView notHeardCountTextView = findViewById(R.id.notHeardButton);

        heardCountTextView.setText("Heard Count: " + heardCount);
        notHeardCountTextView.setText("Not Heard Count: " + notHeardCount);
    }

    private void updateDecibelLevel() {
        decibelLevelTextView.setText("Current Decibel Level: " + currentDecibel + " dB");
    }

    private void endTest() {
        Toast.makeText(this, "Test Ended", Toast.LENGTH_SHORT).show();
        // Create an Intent to pass data to ResultActivity
        Intent intent = new Intent(HearingTestActivity.this, ResultActivity.class);
        intent.putExtra("heardCount", heardCount);  // Pass total heard count
        intent.putExtra("notHeardCount", notHeardCount);  // Pass total not heard count
        intent.putExtra("finalDecibelLevel", currentDecibel); // Pass final decibel level
        startActivity(intent);
        finish(); // End this activity
    }



    private boolean checkHeadphones() {
        return audioManager.isWiredHeadsetOn();
    }
}
