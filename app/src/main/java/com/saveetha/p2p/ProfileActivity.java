package com.saveetha.p2p;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeLightBars(this);
        setContentView(R.layout.activity_profile);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.root), false);

        TextView platformNameTextView = findViewById(R.id.platformNameTextView);
        TextView usernameTextView = findViewById(R.id.usernameTextView);
        TextView detailsTextView = findViewById(R.id.detailsTextView);
        ImageView profileImageView = findViewById(R.id.profileImageView);
        MaterialButton openWebButton = findViewById(R.id.openWebButton);
        MaterialButton backButton = findViewById(R.id.backButton);

        String platformName = getIntent().getStringExtra("PLATFORM_NAME");
        String username = getIntent().getStringExtra("USERNAME");

        if (platformName == null || username == null) {
            finish();
            return;
        }

        platformNameTextView.setText(platformName);
        usernameTextView.setText("@" + username);

        int placeholderResId = Coding.iconForPlatform(platformName);

        if ("GitHub".equals(platformName)) {
            String name = getIntent().getStringExtra("NAME");
            String bio = getIntent().getStringExtra("BIO");
            int publicRepos = getIntent().getIntExtra("PUBLIC_REPOS", 0);
            int followers = getIntent().getIntExtra("FOLLOWERS", 0);
            String avatarUrl = getIntent().getStringExtra("AVATAR_URL");
            String details = "Name: " + (name != null ? name : "N/A")
                    + "\nBio: " + (bio != null ? bio : "No bio")
                    + "\nPublic Repos: " + publicRepos
                    + "\nFollowers: " + followers;
            detailsTextView.setText(details);

            if (avatarUrl != null && !avatarUrl.isEmpty()) {
                Glide.with(this)
                        .load(avatarUrl)
                        .placeholder(placeholderResId)
                        .error(placeholderResId)
                        .circleCrop()
                        .into(profileImageView);
            } else {
                Glide.with(this).load(placeholderResId).circleCrop().into(profileImageView);
            }
        } else if ("LeetCode".equals(platformName)) {
            String realName = getIntent().getStringExtra("REAL_NAME");
            int totalSolved = getIntent().getIntExtra("TOTAL_SOLVED", 0);
            int easySolved = getIntent().getIntExtra("EASY_SOLVED", 0);
            int mediumSolved = getIntent().getIntExtra("MEDIUM_SOLVED", 0);
            int hardSolved = getIntent().getIntExtra("HARD_SOLVED", 0);
            int ranking = getIntent().getIntExtra("RANKING", 0);

            String details = "Name: " + (realName != null ? realName : "N/A")
                    + "\nTotal Solved: " + totalSolved
                    + "\nEasy: " + easySolved
                    + "   •   Medium: " + mediumSolved
                    + "   •   Hard: " + hardSolved
                    + (ranking > 0 ? "\nGlobal Ranking: #" + ranking : "");
            detailsTextView.setText(details);
            Glide.with(this).load(placeholderResId).circleCrop().into(profileImageView);
        } else {
            detailsTextView.setText(
                    "Handle saved locally on your device.\n"
                            + platformName + " does not provide a public stats API, "
                            + "so tap below to open your live profile anytime.");
            Glide.with(this).load(placeholderResId).circleCrop().into(profileImageView);
        }

        openWebButton.setOnClickListener(v ->
                CustomTabsHelper.openUrl(this, Coding.profileUrlFor(platformName, username)));

        backButton.setOnClickListener(v -> finish());
    }
}
