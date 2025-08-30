package com.hello.echocare;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class VisualAcuityTestActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visual_acuity_test);

        ImageView eyeChartImage = findViewById(R.id.eyeChartImage);
        eyeChartImage.setImageResource(R.drawable.eye_chart);
    }
}
