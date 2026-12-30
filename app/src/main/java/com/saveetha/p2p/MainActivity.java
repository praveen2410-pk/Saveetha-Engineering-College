package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Instant launcher activity: goes straight to the dashboard with zero artificial delay or startup sound.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = new Intent(this, dash.class);
        startActivity(intent);
        overridePendingTransition(0, 0);
        finish();
    }
}
