package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class Coding extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeLightBars(this);
        setContentView(R.layout.activity_coding);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.root), false);

        MaterialCardView githubCard = findViewById(R.id.githubCard);
        MaterialCardView leetcodeCard = findViewById(R.id.leetcodeCard);
        MaterialCardView geeksforgeeksCard = findViewById(R.id.geeksforgeeksCard);
        MaterialCardView codingninjasCard = findViewById(R.id.codingninjasCard);

        githubCard.setOnClickListener(v -> animateAndLaunch(v, "GitHub"));
        leetcodeCard.setOnClickListener(v -> animateAndLaunch(v, "LeetCode"));
        geeksforgeeksCard.setOnClickListener(v ->
                Toast.makeText(this, "GeeksforGeeks support will be available soon!", Toast.LENGTH_SHORT).show());
        codingninjasCard.setOnClickListener(v ->
                Toast.makeText(this, "Coding Ninjas support will be available soon!", Toast.LENGTH_SHORT).show());
    }

    private void animateAndLaunch(android.view.View view, String platformName) {
        view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
            view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            Intent intent = new Intent(this, UserInputActivity.class);
            intent.putExtra("PLATFORM_NAME", platformName);
            startActivity(intent);
        }).start();
    }
}
