package com.hello.echocare;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;

public class SoundGenerator {
    private AudioTrack audioTrack;
    private int sampleRate = 44100;

    public SoundGenerator(Context context) {
        audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC,
                sampleRate, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT, AudioTrack.getMinBufferSize(sampleRate,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT),
                AudioTrack.MODE_STREAM);
    }

    public void playTone(int decibel) {
        int frequency = 1000; // Example frequency in Hz
        int volume = decibelToVolume(decibel);
        int duration = 2000; // Duration in milliseconds
        int bufferSize = AudioTrack.getMinBufferSize(sampleRate,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        short[] buffer = new short[bufferSize];
        double angle = 2.0 * Math.PI * frequency / sampleRate;
        for (int i = 0; i < bufferSize; i++) {
            buffer[i] = (short) (Math.sin(angle * i) * volume);
        }
        audioTrack.play();
        audioTrack.write(buffer, 0, buffer.length);
    }

    private int decibelToVolume(int decibel) {
        // Convert decibel level to volume level for audio playback
        return (int) (Math.pow(10, decibel / 20.0) * 32767 / 10);
    }

    public void release() {
        if (audioTrack != null) {
            audioTrack.stop();
            audioTrack.release();
        }
    }
}
