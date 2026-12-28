package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class Coding extends AppCompatActivity {
    private static final String TAG = "CodingActivity";
    private MaterialCardView githubCard, leetcodeCard, geeksforgeeksCard, codingninjasCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coding);

        // Initialize UI elements
        githubCard = findViewById(R.id.githubCard);
        leetcodeCard = findViewById(R.id.leetcodeCard);
        geeksforgeeksCard = findViewById(R.id.geeksforgeeksCard);
        codingninjasCard = findViewById(R.id.codingninjasCard);

        // Set click listeners for static cards
        githubCard.setOnClickListener(v -> {
            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                launchUserInputActivity("GitHub");
            }).start();
        });
        leetcodeCard.setOnClickListener(v -> {
            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                launchUserInputActivity("LeetCode");
            }).start();
        });
        geeksforgeeksCard.setOnClickListener(v -> {
//            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
//                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
//                launchUserInputActivity("GeeksforGeeks");
//            }).start();
            Toast.makeText(this, "GeeksforGeeks support will be available soon!", Toast.LENGTH_SHORT).show();
        });
        codingninjasCard.setOnClickListener(v -> {
//            v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
//                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
//                launchUserInputActivity("Coding Ninjas");
//            }).start();
            Toast.makeText(this, "Coding Ninjas support will be available soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void launchUserInputActivity(String platformName) {
        Intent intent = new Intent(this, UserInputActivity.class);
        intent.putExtra("PLATFORM_NAME", platformName);
        startActivity(intent);
    }
}