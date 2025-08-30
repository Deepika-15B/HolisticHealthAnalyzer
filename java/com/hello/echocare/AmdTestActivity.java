package com.hello.echocare;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AmdTestActivity extends AppCompatActivity {

    private ImageView amslerGrid;
    private Button btnLeftEye, btnRightEye, btnSubmit;
    private RadioGroup distortionGroup;
    private RadioButton rbYes, rbNo;
    private boolean isLeftEyeTested = false, isRightEyeTested = false;
    private String testResultLeft = "Not Tested", testResultRight = "Not Tested";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_amd_test);

        // Initialize UI Elements
        amslerGrid = findViewById(R.id.amslerGrid);
        btnLeftEye = findViewById(R.id.btnLeftEye);
        btnRightEye = findViewById(R.id.btnRightEye);
        btnSubmit = findViewById(R.id.btnSubmit);
        distortionGroup = findViewById(R.id.distortionGroup);
        rbYes = findViewById(R.id.rbYes);
        rbNo = findViewById(R.id.rbNo);

        // Left Eye Test
        btnLeftEye.setOnClickListener(view -> {
            isLeftEyeTested = true;
            Toast.makeText(this, "Close your right eye and observe the grid", Toast.LENGTH_SHORT).show();
        });

        // Right Eye Test
        btnRightEye.setOnClickListener(view -> {
            isRightEyeTested = true;
            Toast.makeText(this, "Close your left eye and observe the grid", Toast.LENGTH_SHORT).show();
        });

        // Submit Test Results
        btnSubmit.setOnClickListener(view -> {
            if (!isLeftEyeTested || !isRightEyeTested) {
                Toast.makeText(this, "Please complete both eye tests", Toast.LENGTH_LONG).show();
                return;
            }

            int selectedId = distortionGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select whether you see distortions", Toast.LENGTH_LONG).show();
                return;
            }

            if (selectedId == R.id.rbYes) {
                testResultLeft = "Distortion Detected";
                testResultRight = "Distortion Detected";
            } else {
                testResultLeft = "Normal Vision";
                testResultRight = "Normal Vision";
            }

            // Save Test Result in Shared Preferences
            SharedPreferences preferences = getSharedPreferences("AmdTestResults", MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("LeftEye", testResultLeft);
            editor.putString("RightEye", testResultRight);
            editor.apply();

            // Navigate to Result Activity
            Intent intent = new Intent(AmdTestActivity.this, AmdTestResultActivity.class);
            startActivity(intent);
        });
    }
}
