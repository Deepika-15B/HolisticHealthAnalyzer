package com.hello.echocare;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class AstigmatismTestActivity extends AppCompatActivity {

    private ImageView testImage;
    private Button btnOption1, btnOption2, btnOption3;
    private int currentIndex = 0;

    // Array of test images
    private int[] testImages = {
            R.drawable.test_pattern1,
            R.drawable.test_pattern2,
            R.drawable.test_pattern3,
            R.drawable.test_pattern4
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_astigmatism_test);

        testImage = findViewById(R.id.testImage);
        btnOption1 = findViewById(R.id.btnOption1);
        btnOption2 = findViewById(R.id.btnOption2);
        btnOption3 = findViewById(R.id.btnOption3);

        // Set initial image
        testImage.setImageResource(testImages[currentIndex]);

        View.OnClickListener optionClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Record response (Store in database or SharedPreferences if needed)
                nextImage();
            }
        };

        btnOption1.setOnClickListener(optionClickListener);
        btnOption2.setOnClickListener(optionClickListener);
        btnOption3.setOnClickListener(optionClickListener);
    }

    private void nextImage() {
        if (currentIndex < testImages.length - 1) {
            currentIndex++;
            testImage.setImageResource(testImages[currentIndex]);
        } else {
            // Test completed, navigate to results
            Intent intent = new Intent(AstigmatismTestActivity.this, ResultActivity.class);
            startActivity(intent);
            finish();
        }
    }
}
