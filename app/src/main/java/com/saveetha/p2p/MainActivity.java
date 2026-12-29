package com.saveetha.p2p;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final int SPLASH_DURATION_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private MediaPlayer soundEffect;
    private final Runnable navigateRunnable = () -> {
        Intent intent = new Intent(MainActivity.this, dash.class);
        startActivity(intent);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeLightBars(this);
        setContentView(R.layout.activity_main);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.root), false);

        TextView versionText = findViewById(R.id.textView);
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            versionText.setText(getString(R.string.version_format, info.versionName));
        } catch (PackageManager.NameNotFoundException ignored) {
            versionText.setText(R.string.app_version);
        }

        ImageView imageView = findViewById(R.id.imageview);
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.anim);
        imageView.startAnimation(anim);

        soundEffect = MediaPlayer.create(this, R.raw.sound_effect);
        if (soundEffect != null) {
            soundEffect.start();
        }

        handler.postDelayed(navigateRunnable, SPLASH_DURATION_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        if (soundEffect != null) {
            soundEffect.release();
            soundEffect = null;
        }
        super.onDestroy();
    }
}
