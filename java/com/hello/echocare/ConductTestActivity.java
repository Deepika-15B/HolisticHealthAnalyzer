package com.hello.echocare;



import android.app.Activity;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class ConductTestActivity extends Activity {

    private TextView instructionsTextView;
    private Button playSoundButton;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conduct_test);

        // Initialize UI elements
        instructionsTextView = findViewById(R.id.instructions_text);
        playSoundButton = findViewById(R.id.play_sound_button);

        // Set initial instructions
        instructionsTextView.setText("Press 'Play Sound' to start the hearing test.");

        // Set up the button click listener
        playSoundButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Play the test sound
                playTestSound();
            }
        });
    }

    private void playTestSound() {
        // Example sound resource; you should replace it with your own sound file
        int soundResourceId = R.raw.test_sound; // Ensure you have a test_sound.mp3 in res/raw/

        // Release any existing media player
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }

        // Create a new MediaPlayer and start playing the sound
        mediaPlayer = MediaPlayer.create(this, soundResourceId);
        mediaPlayer.start();

        // Update instructions
        instructionsTextView.setText("Listening to the sound. Please respond.");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
