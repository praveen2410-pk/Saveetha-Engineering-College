package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {
    private static final String TAG = "ProfileActivity";
    private TextView platformNameTextView, usernameTextView, detailsTextView;
    private ImageView profileImageView;
    private MaterialButton backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeLightBars(this);
        setContentView(R.layout.activity_profile);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.root), false);

        // Initialize UI elements
        platformNameTextView = findViewById(R.id.platformNameTextView);
        usernameTextView = findViewById(R.id.usernameTextView);
        detailsTextView = findViewById(R.id.detailsTextView);
        profileImageView = findViewById(R.id.profileImageView);
        backButton = findViewById(R.id.backButton);

        // Get data from intent
        String platformName = getIntent().getStringExtra("PLATFORM_NAME");
        String username = getIntent().getStringExtra("USERNAME");

        if (platformName == null || username == null) {
            finish();
            return;
        }

        platformNameTextView.setText(platformName);
        usernameTextView.setText(username);

        int placeholderResId;
        if (platformName.equals("LeetCode")) {
            placeholderResId = R.drawable.leet;
        } else if (platformName.equals("GeeksforGeeks")) {
            placeholderResId = R.drawable.gg;
        } else if (platformName.equals("Coding Ninjas")) {
            placeholderResId = R.drawable.ninja;
        } else {
            placeholderResId = R.drawable.saveethalogo; // Fallback placeholder
        }

        // Display platform-specific details and profile photo
        if (platformName.equals("GitHub")) {
            String name = getIntent().getStringExtra("NAME");
            String bio = getIntent().getStringExtra("BIO");
            int publicRepos = getIntent().getIntExtra("PUBLIC_REPOS", 0);
            String avatarUrl = getIntent().getStringExtra("AVATAR_URL");
            String details = "Name: " + name + "\nBio: " + bio + "\nPublic Repos: " + publicRepos;
            detailsTextView.setText(details);
            if (avatarUrl != null && !avatarUrl.isEmpty()) {
                Glide.with(this)
                        .load(avatarUrl)
                        .placeholder(placeholderResId)
                        .error(placeholderResId)
                        .circleCrop()
                        .into(profileImageView);
            } else {
                Glide.with(this)
                        .load(placeholderResId)
                        .circleCrop()
                        .into(profileImageView);
            }
        } else if (platformName.equals("LeetCode")) {
            String realName = getIntent().getStringExtra("REAL_NAME");
            int totalSolved = getIntent().getIntExtra("TOTAL_SOLVED", 0);
            int easySolved = getIntent().getIntExtra("EASY_SOLVED", 0);
            int mediumSolved = getIntent().getIntExtra("MEDIUM_SOLVED", 0);
            int hardSolved = getIntent().getIntExtra("HARD_SOLVED", 0);
            float acceptanceRate = getIntent().getFloatExtra("ACCEPTANCE_RATE", 0.0f);
            int ranking = getIntent().getIntExtra("RANKING", 0);
            String details = "Real Name: " + realName +
                    "\nTotal Solved: " + totalSolved +
                    "\nEasy Solved: " + easySolved +
                    "\nMedium Solved: " + mediumSolved +
                    "\nHard Solved: " + hardSolved +
                    "\nAcceptance Rate: " + String.format("%.2f%%", acceptanceRate) +
                    "\nRanking: " + ranking;
            detailsTextView.setText(details);
            Glide.with(this)
                    .load(placeholderResId)
                    .circleCrop()
                    .into(profileImageView);
        } else if (platformName.equals("GeeksforGeeks")) {
            int overallCodingScore = getIntent().getIntExtra("OVERALL_CODING_SCORE", 0);
            int totalProblemsSolved = getIntent().getIntExtra("TOTAL_PROBLEMS_SOLVED", 0);
            int articlesPublished = getIntent().getIntExtra("ARTICLES_PUBLISHED", 0);
            String details = "Overall Coding Score: " + overallCodingScore +
                    "\nTotal Problems Solved: " + totalProblemsSolved +
                    "\nArticles Published: " + articlesPublished;
            detailsTextView.setText(details);
            Glide.with(this)
                    .load(placeholderResId)
                    .circleCrop()
                    .into(profileImageView);
        } else if (platformName.equals("Coding Ninjas")) {
            String level = getIntent().getStringExtra("LEVEL");
            int problemsSolved = getIntent().getIntExtra("PROBLEMS_SOLVED", 0);
            int contestsParticipated = getIntent().getIntExtra("CONTESTS_PARTICIPATED", 0);
            String details = "Level: " + level +
                    "\nProblems Solved: " + problemsSolved +
                    "\nContests Participated: " + contestsParticipated;
            detailsTextView.setText(details);
            Glide.with(this)
                    .load(placeholderResId)
                    .circleCrop()
                    .into(profileImageView);
        }

        // Back button click listener
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, Coding.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}