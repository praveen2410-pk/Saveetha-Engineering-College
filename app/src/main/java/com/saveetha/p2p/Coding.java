package com.saveetha.p2p;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class Coding extends AppCompatActivity {

    private DatabaseHandler db;
    private LinearLayout savedContainer;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_coding);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Coding Profiles");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.root), false);

        db = new DatabaseHandler(this);
        savedContainer = findViewById(R.id.savedProfilesContainer);
        emptyText = findViewById(R.id.emptySavedProfilesText);

        MaterialCardView githubCard = findViewById(R.id.githubCard);
        MaterialCardView leetcodeCard = findViewById(R.id.leetcodeCard);
        MaterialCardView geeksforgeeksCard = findViewById(R.id.geeksforgeeksCard);
        MaterialCardView codingninjasCard = findViewById(R.id.codingninjasCard);

        githubCard.setOnClickListener(v -> animateAndLaunch(v, "GitHub"));
        leetcodeCard.setOnClickListener(v -> animateAndLaunch(v, "LeetCode"));
        geeksforgeeksCard.setOnClickListener(v -> animateAndLaunch(v, "GeeksforGeeks"));
        codingninjasCard.setOnClickListener(v -> animateAndLaunch(v, "Coding Ninjas"));

        renderSavedProfiles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderSavedProfiles();
    }

    private void renderSavedProfiles() {
        List<DatabaseHandler.SavedProfile> profiles = db.getAllProfiles();
        savedContainer.removeAllViews();
        emptyText.setVisibility(profiles.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (DatabaseHandler.SavedProfile profile : profiles) {
            View item = inflater.inflate(R.layout.item_saved_coding_profile, savedContainer, false);
            ImageView icon = item.findViewById(R.id.savedPlatformIcon);
            TextView title = item.findViewById(R.id.savedPlatformTitle);
            TextView handle = item.findViewById(R.id.savedPlatformHandle);
            TextView updated = item.findViewById(R.id.savedUpdatedText);
            TextView stats = item.findViewById(R.id.savedStatsText);
            MaterialButton openBtn = item.findViewById(R.id.savedOpenWebButton);
            MaterialButton refreshBtn = item.findViewById(R.id.savedRefreshButton);
            MaterialButton removeBtn = item.findViewById(R.id.savedDeleteButton);

            icon.setImageResource(iconForPlatform(profile.platform));
            title.setText(profile.platform);
            handle.setText("@" + profile.username);
            if (profile.updatedAt > 0) {
                updated.setText(DateUtils.getRelativeTimeSpanString(
                        profile.updatedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS));
            } else {
                updated.setText("Saved");
            }
            stats.setText(summarizeStats(profile.platform, profile.profileData));

            item.setOnClickListener(v -> openProfileDetails(profile));
            openBtn.setOnClickListener(v ->
                    CustomTabsHelper.openUrl(this, profileUrlFor(profile.platform, profile.username)));
            refreshBtn.setOnClickListener(v -> launchInput(profile.platform, profile.username));
            removeBtn.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("Remove Profile")
                    .setMessage("Remove saved " + profile.platform + " handle (@" + profile.username + ")?")
                    .setPositiveButton("Remove", (d, w) -> {
                        db.deleteProfile(profile.platform);
                        renderSavedProfiles();
                    })
                    .setNegativeButton("Cancel", null)
                    .show());

            savedContainer.addView(item);
        }
    }

    private void openProfileDetails(DatabaseHandler.SavedProfile profile) {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("PLATFORM_NAME", profile.platform);
        intent.putExtra("USERNAME", profile.username);
        try {
            JSONObject obj = new JSONObject(profile.profileData);
            if ("GitHub".equals(profile.platform)) {
                intent.putExtra("NAME", obj.optString("name", "N/A"));
                intent.putExtra("BIO", obj.optString("bio", "No bio"));
                intent.putExtra("PUBLIC_REPOS", obj.optInt("public_repos", 0));
                intent.putExtra("FOLLOWERS", obj.optInt("followers", 0));
                intent.putExtra("AVATAR_URL", obj.optString("avatar_url", ""));
            } else if ("LeetCode".equals(profile.platform)) {
                intent.putExtra("REAL_NAME", obj.optString("realName", "N/A"));
                intent.putExtra("TOTAL_SOLVED", obj.optInt("totalSolved", 0));
                intent.putExtra("EASY_SOLVED", obj.optInt("easySolved", 0));
                intent.putExtra("MEDIUM_SOLVED", obj.optInt("mediumSolved", 0));
                intent.putExtra("HARD_SOLVED", obj.optInt("hardSolved", 0));
                intent.putExtra("RANKING", obj.optInt("ranking", 0));
            }
        } catch (JSONException ignored) {
        }
        startActivity(intent);
    }

    private static String summarizeStats(String platform, String json) {
        try {
            JSONObject obj = new JSONObject(json);
            if ("GitHub".equals(platform)) {
                int repos = obj.optInt("public_repos", 0);
                int followers = obj.optInt("followers", 0);
                return "Public Repos: " + repos + "  •  Followers: " + followers;
            } else if ("LeetCode".equals(platform)) {
                int total = obj.optInt("totalSolved", 0);
                int easy = obj.optInt("easySolved", 0);
                int med = obj.optInt("mediumSolved", 0);
                int hard = obj.optInt("hardSolved", 0);
                return "Solved: " + total + "  (E: " + easy + " • M: " + med + " • H: " + hard + ")";
            }
        } catch (JSONException ignored) {
        }
        return "Profile handle saved. Tap Open to view your live stats in browser.";
    }

    public static int iconForPlatform(String platform) {
        switch (platform) {
            case "GitHub":
                return R.drawable.git;
            case "LeetCode":
                return R.drawable.leet;
            case "GeeksforGeeks":
                return R.drawable.gg;
            case "Coding Ninjas":
                return R.drawable.ninja;
            default:
                return R.drawable.coding;
        }
    }

    public static String profileUrlFor(String platform, String username) {
        String encoded = Uri.encode(username != null ? username.trim() : "");
        switch (platform) {
            case "GitHub":
                return "https://github.com/" + encoded;
            case "LeetCode":
                return "https://leetcode.com/u/" + encoded + "/";
            case "GeeksforGeeks":
                return "https://www.geeksforgeeks.org/user/" + encoded + "/";
            case "Coding Ninjas":
                return "https://www.naukri.com/code360/profile/" + encoded;
            default:
                return "";
        }
    }

    private void animateAndLaunch(View view, String platformName) {
        String existing = db.getUsername(platformName);
        view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).withEndAction(() -> {
            view.animate().scaleX(1f).scaleY(1f).setDuration(90).start();
            launchInput(platformName, existing);
        }).start();
    }

    private void launchInput(String platformName, String prefillUsername) {
        Intent intent = new Intent(this, UserInputActivity.class);
        intent.putExtra("PLATFORM_NAME", platformName);
        if (prefillUsername != null && !prefillUsername.isEmpty()) {
            intent.putExtra("PREFILL_USERNAME", prefillUsername);
        }
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
