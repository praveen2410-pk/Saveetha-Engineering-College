package com.saveetha.p2p;

import static androidx.core.content.ContextCompat.startActivity;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.media.MediaPlayer;


public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Load the sound effect
        MediaPlayer soundEffect = MediaPlayer.create(this, R.raw.sound_effect); // Ensure sound_effect.mp3 is in res/raw

        // Apply new animation to ImageView
        ImageView imageView = findViewById(R.id.imageview);
        Animation subtleZoomSlideBounce= AnimationUtils.loadAnimation(this, R.anim.anim);
        imageView.startAnimation(subtleZoomSlideBounce);

        // Play sound when animation starts
        soundEffect.start();

        // Splash screen delay
        int splashDuration = 1500; // Adjust this time if needed
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Start the next activity (dash screen)
                Intent intent = new Intent(MainActivity.this, dash.class);
                startActivity(intent);
                finish();

                // Release MediaPlayer resources
                if (soundEffect != null) {
                    soundEffect.release();
                }
            }
        }, splashDuration);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        MediaPlayer soundEffect = MediaPlayer.create(this, R.raw.sound_effect);
        if (soundEffect != null) {
            soundEffect.release();
        }
    }
}
