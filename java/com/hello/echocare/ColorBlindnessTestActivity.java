package com.hello.echocare;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class ColorBlindnessTestActivity extends AppCompatActivity {

    private int[] testImages = {R.drawable.ishihara_1, R.drawable.ishihara_2, R.drawable.ishihara_3};
    private int currentIndex = 0;
    private ImageView colorTestImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_color_blindness_test);

        colorTestImage = findViewById(R.id.colorTestImage);
        colorTestImage.setImageResource(testImages[currentIndex]);

        colorTestImage.setOnClickListener(view -> {
            currentIndex = (currentIndex + 1) % testImages.length;
            colorTestImage.setImageResource(testImages[currentIndex]);
        });
    }
}
