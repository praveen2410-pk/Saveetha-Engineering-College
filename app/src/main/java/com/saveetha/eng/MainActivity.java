package com.saveetha.eng;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        int splash = 1000;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent a= new Intent(MainActivity.this,dash.class);
                startActivity(a);
                finish();

            }
        }, splash);
    }

}