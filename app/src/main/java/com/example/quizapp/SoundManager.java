package com.example.quizapp;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

public class SoundManager {
    private MediaPlayer backgroundMusic;
    private SoundPool soundPool;
    private int correctSoundId;
    private int wrongSoundId;
    private boolean isMusicPlaying = false;
    private Context context;

    public SoundManager(Context context) {
        this.context = context;
        initSounds();
    }

    private void initSounds() {
        backgroundMusic = MediaPlayer.create(context, R.raw.background_music);
        if (backgroundMusic != null) {
            backgroundMusic.setLooping(true);
            backgroundMusic.setVolume(0.5f, 0.5f);
        }

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(audioAttributes)
                .build();

        correctSoundId = soundPool.load(context, R.raw.correct_sound, 1);
        wrongSoundId   = soundPool.load(context, R.raw.wrong_sound, 1);
    }

    public void startBackgroundMusic() {
        if (backgroundMusic != null && !isMusicPlaying) {
            backgroundMusic.start();
            isMusicPlaying = true;
        }
    }

    public void stopBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isPlaying()) {
            backgroundMusic.pause();
            isMusicPlaying = false;
        }
    }

    public void playCorrectSound() {
        if (soundPool != null) {
            soundPool.play(correctSoundId, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    public void playWrongSound() {
        if (soundPool != null) {
            backgroundMusic.setVolume(0.8f, 0.8f);
            soundPool.play(wrongSoundId, 2.0f, 2.0f, 1, 0, 1.0f);
        }
    }

    public void release() {
        if (backgroundMusic != null) {
            backgroundMusic.release();
            backgroundMusic = null;
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }
}