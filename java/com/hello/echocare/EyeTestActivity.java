package com.hello.echocare;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class EyeTestActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TestAdapter testAdapter;
    private List<TestModel> testList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eye_test);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        testList = new ArrayList<>();
        testList.add(new TestModel("Myopia Test", R.drawable.ic_myopia, MyopiaTestActivity.class));
        testList.add(new TestModel("Hyperopia Test", R.drawable.ic_hyperopia, HyperopiaTestActivity.class));
        testList.add(new TestModel("Color Blindness Test", R.drawable.ic_color_blindness, ColorBlindnessTestActivity.class));
        testList.add(new TestModel("Visual Acuity Test", R.drawable.ic_visual_acuity, VisualAcuityTestActivity.class));
        testList.add(new TestModel("Astigmatism Test", R.drawable.ic_astigmatism, AstigmatismTestActivity.class));
        testList.add(new TestModel("Photophobia Test", R.drawable.ic_photophobia, PhotophobiaTestActivity.class));
        testList.add(new TestModel("AMD Test", R.drawable.ic_amd, AmdTestActivity.class));

        testAdapter = new TestAdapter(testList, this);
        recyclerView.setAdapter(testAdapter);
    }
}
