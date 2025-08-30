package com.hello.echocare;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ReadingTestActivity extends AppCompatActivity {

    private TextView quoteText;
    private Button btnLeftEye, btnRightEye, btnCompleteTest;
    private boolean leftEyeRead = false, rightEyeRead = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reading_test);

        quoteText = findViewById(R.id.quoteText);
        btnLeftEye = findViewById(R.id.btnLeftEye);
        btnRightEye = findViewById(R.id.btnRightEye);
        btnCompleteTest = findViewById(R.id.btnCompleteTest);

        btnLeftEye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                leftEyeRead = true;
                btnLeftEye.setEnabled(false);
            }
        });

        btnRightEye.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rightEyeRead = true;
                btnRightEye.setEnabled(false);
            }
        });

        btnCompleteTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (leftEyeRead && rightEyeRead) {
                    Intent intent = new Intent(ReadingTestActivity.this, ResultActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    btnCompleteTest.setText("Complete both tests first!");
                }
            }
        });
    }
}
