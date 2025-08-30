package com.hello.echocare;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

public class AudiometryActivity extends Activity {

    private static final int PERMISSION_REQUEST_CODE = 200;
    private static final double NOISE_THRESHOLD_DB = 15.0; // Set a noise threshold

    private TextView decibelTextView;
    private Button startTestButton, saveResultsButton, shareResultsButton;
    private AudioRecord audioRecord;
    private boolean isRecording = false;
    private Handler handler;
    private Runnable runnable;
    private double maxDecibel = -110.00;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audiometry);

        decibelTextView = findViewById(R.id.decibel_text);
        startTestButton = findViewById(R.id.start_test_button);
        saveResultsButton = findViewById(R.id.save_results_button);
        shareResultsButton = findViewById(R.id.share_results_button);

        startTestButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRecording) {
                    stopRecording();
                } else {
                    if (checkPermission()) {
                        startRecording();
                    } else {
                        requestPermission();
                    }
                }

            }
        });

        handler = new Handler();
        runnable = new Runnable() {
            @Override
            public void run() {
                if (isRecording) {
                    updateDecibelLevel();
                    handler.postDelayed(this, 1000);
                }
            }
        };

        saveResultsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAudiometryResults();
            }
        });

        shareResultsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResults();
            }
        });
    }

    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startRecording();
            } else {
                Toast.makeText(this, "Permission denied. Cannot access microphone.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void startRecording() {
        int sampleRate = 44100;
        int bufferSize = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);

        if (bufferSize == AudioRecord.ERROR || bufferSize == AudioRecord.ERROR_BAD_VALUE) {
            bufferSize = 2048; // Fallback to a default buffer size
        }

        audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC, sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize);
        audioRecord.startRecording();
        isRecording = true;
        maxDecibel = -110.00;
        startTestButton.setText("Stop Test");
        handler.post(runnable);
    }



    private void stopRecording() {
        if (audioRecord != null) {
            audioRecord.stop();
            audioRecord.release();
            audioRecord = null;
            isRecording = false;
            startTestButton.setText("Start Test");

            // Show save and share buttons if noise level is within acceptable range
            if (maxDecibel <= NOISE_THRESHOLD_DB) {
                saveResultsButton.setVisibility(View.VISIBLE);
                shareResultsButton.setVisibility(View.VISIBLE);
            }

            handler.removeCallbacks(runnable);
        }
    }

    private void updateDecibelLevel() {
        if (audioRecord == null) return;

        short[] buffer = new short[2048];
        int read = audioRecord.read(buffer, 0, buffer.length);
        if (read > 0) {
            double sum = 0;
            for (short soundLevel : buffer) {
                sum += soundLevel * soundLevel;
            }
            double rms = Math.sqrt(sum / read);
            double db = 20 * Math.log10(rms / 32768.0);
            if (rms > 0) {  // Avoid log10(0) which returns -Infinity
                maxDecibel = Math.max(maxDecibel, db);
            }
            decibelTextView.setText(String.format("Sound Level: %.2f dB", db));

            if (db > NOISE_THRESHOLD_DB) {
                Toast.makeText(this, "Warning: Environment is too noisy!", Toast.LENGTH_SHORT).show();
                stopRecording();
            }
        }
    }





    private void shareResults() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        String shareText = String.format("Audiometry Test Result: Max Decibel Level: %.2f dB", maxDecibel);
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share via"));
    }

    private void saveAudiometryResults() {
        String fileName = "audiometry_test_history.txt";
        String results = String.format("Audiometry Test Results:\nMax Decibel Level: %.2f dB", maxDecibel); // Two line breaks

        try (FileOutputStream fos = openFileOutput(fileName, MODE_APPEND)) {
            fos.write(results.getBytes());
            Toast.makeText(this, "Results saved to dashboard.", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving results.", Toast.LENGTH_SHORT).show();
        }
    }






    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopRecording();
    }
}
