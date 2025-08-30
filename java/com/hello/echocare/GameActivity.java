package com.hello.echocare;

import static com.hello.echocare.R.*;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private MediaPlayer mediaPlayer;
    private ImageView imageView;
    private Button playSoundButton;
    private ImageButton[] imageButtons;
    private TextView feedbackTextView;

    private int currentSoundId;
    private int[] soundIds = {R.raw.sound1, R.raw.sound2, R.raw.sound3}; // Add more sound resources
    private int[] imageIds = {R.drawable.image1, R.drawable.image2, R.drawable.image3}; // Add corresponding image resources

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        Button buttonItem1 = findViewById(R.id.button_item_1);
        Button buttonItem2 = findViewById(R.id.button_item_2);
        Button buttonItem3 = findViewById(R.id.button_item_3);

        // Example item names
        String[] itemNames = {"Violin", "Lion", "Cow"};

        // Set text dynamically
        buttonItem1.setText(itemNames[0]);
        buttonItem2.setText(itemNames[1]);
        buttonItem3.setText(itemNames[2]);

        imageView = findViewById(R.id.imageView);
        playSoundButton = findViewById(R.id.playSoundButton);
        feedbackTextView = findViewById(R.id.feedbackTextView);

        // Initialize image buttons
        imageButtons = new ImageButton[3]; // Adjust size if needed
        imageButtons[0] = findViewById(R.id.imageButton1);
        imageButtons[1] = findViewById(R.id.imageButton2);
        imageButtons[2] = findViewById(R.id.imageButton3);

        // Set up image button click listeners
        for (int i = 0; i < imageButtons.length; i++) {
            final int index = i;
            imageButtons[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    checkMatch(index);
                }
            });
        }

        // Play sound button listener
        playSoundButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playRandomSound();
            }
        });

        // Initialize with a random sound
        playRandomSound();
    }

    private void playRandomSound() {
        // Release previous MediaPlayer if exists
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }

        // Choose a random sound
        currentSoundId = soundIds[(int) (Math.random() * soundIds.length)];
        mediaPlayer = MediaPlayer.create(this, currentSoundId);
        mediaPlayer.start();

        // Set image to match the sound
        int imageIndex = findImageIndexForSound(currentSoundId);
        if (imageIndex != -1) {
            imageView.setImageResource(imageIds[imageIndex]);
        }
    }

    private void checkMatch(int index) {
        if (imageIds[index] == findImageForSound(currentSoundId)) {
            feedbackTextView.setText("Correct!");
        } else {
            feedbackTextView.setText("Try Again!");
        }
    }

    private int findImageIndexForSound(int soundId) {
        for (int i = 0; i < soundIds.length; i++) {
            if (soundIds[i] == soundId) {
                return i;
            }
        }
        return -1;
    }

    private int findImageForSound(int soundId) {
        int index = findImageIndexForSound(soundId);
        return (index != -1) ? imageIds[index] : -1;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
    }
}
