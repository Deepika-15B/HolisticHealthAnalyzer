package com.hello.echocare;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.app.AlertDialog;
import android.content.DialogInterface;

public class MyopiaTestActivity extends AppCompatActivity {

    private TextView instructionText, quoteText;
    private Button nextButton, finishButton;
    private int step = 0;
    private String[] instructions = {
            "Hold your phone **50cm away** from your eyes.",
            "Close your **left eye** and read the quote aloud.",
            "Close your **right eye** and read the quote aloud.",
            "Tap 'Finish' to see the result."
    };

    private String[] quotes = {
            "The only way to do great work is to love what you do.",
            "Do what you can, with what you have, where you are.",
            "Act as if what you do makes a difference. It does.",
            "Believe you can and you're halfway there."
    };

    private int quoteIndex = 0;
    private boolean leftEyeClear = false, rightEyeClear = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_myopia_test);

        instructionText = findViewById(R.id.instructionText);
        quoteText = findViewById(R.id.quoteText);
        nextButton = findViewById(R.id.nextButton);
        finishButton = findViewById(R.id.finishButton);

        instructionText.setText(instructions[step]);
        quoteText.setVisibility(View.GONE);
        finishButton.setVisibility(View.GONE);

        nextButton.setOnClickListener(v -> proceedToNextStep());
        finishButton.setOnClickListener(v -> showResultDialog());
    }

    private void proceedToNextStep() {
        step++;

        if (step == 1 || step == 2) {
            quoteText.setVisibility(View.VISIBLE);
            quoteText.setText(quotes[quoteIndex]);
            quoteIndex = (quoteIndex + 1) % quotes.length;
        } else if (step == 3) {
            finishButton.setVisibility(View.VISIBLE);
            nextButton.setVisibility(View.GONE);
        }

        instructionText.setText(instructions[step]);
    }

    private void showResultDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Test Result");

        String result;
        if (!leftEyeClear && !rightEyeClear) {
            result = "Your vision may be affected in both eyes. Consider consulting an eye specialist.";
        } else if (!leftEyeClear) {
            result = "You may have vision issues in your **left eye**. Consider a check-up.";
        } else if (!rightEyeClear) {
            result = "You may have vision issues in your **right eye**. Consider a check-up.";
        } else {
            result = "Your vision seems fine at this distance!";
        }

        builder.setMessage(result);
        builder.setPositiveButton("OK", (dialog, which) -> finish());
        builder.show();
    }
}
