package com.hello.echocare;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.hello.echocare.R;

public class EducationalContentActivity extends AppCompatActivity {

    private TextView contentTextView;
    private Button backButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_educational_content);


        contentTextView = findViewById(R.id.contentTextView);
        backButton = findViewById(R.id.backButton);

        // Load educational content (This could be fetched from a database or an API in a real app)
        loadEducationalContent();


        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Closes the activity and returns to the previous one
            }
        });
    }

    private void loadEducationalContent() {

        String content = "Welcome to the Hearing Health Education Section!\n\n" +
                "1. Protect your hearing by avoiding loud noises.\n" +
                "2. Use earplugs in noisy environments.\n" +
                "3. Regularly check your hearing with the ENT specialist.\n" +
                "4. Seek medical advice if you notice hearing loss.\n" +
                "5. Maintain a healthy diet and lifestyle to support hearing health.\n\n" +
                "Stay informed and take care of your hearing!";

        contentTextView.setText(content);
    }
}
