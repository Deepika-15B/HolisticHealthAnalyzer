package com.hello.echocare;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AmdTestResultActivity extends AppCompatActivity {

    private TextView resultTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_amd_test_result);

        resultTextView = findViewById(R.id.resultTextView);

        SharedPreferences preferences = getSharedPreferences("AmdTestResults", MODE_PRIVATE);
        String leftEyeResult = preferences.getString("LeftEye", "Not Tested");
        String rightEyeResult = preferences.getString("RightEye", "Not Tested");

        resultTextView.setText("Left Eye: " + leftEyeResult + "\nRight Eye: " + rightEyeResult);
    }
}
