package com.saveetha.p2p;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class UserInputActivity extends AppCompatActivity {
    private static final String TAG = "UserInputActivity";
    private TextInputEditText userInputEditText;
    private MaterialButton searchButton;
    private ProgressBar loadingProgressBar;
    private String platformName;
    private RequestQueue requestQueue;
    private DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeLightBars(this);
        setContentView(R.layout.activity_user_input);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.root), true);

        TextView platformNameTextView = findViewById(R.id.platformNameTextView);
        userInputEditText = findViewById(R.id.userInputEditText);
        searchButton = findViewById(R.id.searchButton);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);

        db = new DatabaseHandler(this);
        requestQueue = Volley.newRequestQueue(getApplicationContext());

        platformName = getIntent().getStringExtra("PLATFORM_NAME");
        if (platformName == null || !Arrays.asList("GitHub", "LeetCode", "GeeksforGeeks", "Coding Ninjas").contains(platformName)) {
            Toast.makeText(this, "Invalid platform", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        platformNameTextView.setText(platformName);
        userInputEditText.setHint("Enter " + platformName + " Username");

        String prefill = getIntent().getStringExtra("PREFILL_USERNAME");
        if (prefill != null && !prefill.isEmpty()) {
            userInputEditText.setText(prefill);
            userInputEditText.setSelection(prefill.length());
        }

        boolean hasLiveApi = "GitHub".equals(platformName) || "LeetCode".equals(platformName);
        searchButton.setText(hasLiveApi ? "Fetch & Save Profile" : "Save Profile Handle");

        searchButton.setOnClickListener(v -> {
            String username = userInputEditText.getText() != null
                    ? userInputEditText.getText().toString().trim()
                    : "";
            if (username.isEmpty() || username.contains(" ")) {
                Toast.makeText(this, "Enter a valid username (no spaces)", Toast.LENGTH_SHORT).show();
                return;
            }
            if ("GitHub".equals(platformName)) {
                fetchGitHubProfile(username);
            } else if ("LeetCode".equals(platformName)) {
                fetchLeetCodeProfile(username);
            } else {
                saveBookmarkOnlyProfile(username);
            }
        });
    }

    private void setLoading(boolean loading) {
        searchButton.setEnabled(!loading);
        if (loadingProgressBar != null) {
            loadingProgressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
    }

    private void fetchGitHubProfile(String username) {
        setLoading(true);
        String url = "https://api.github.com/users/" + Uri.encode(username);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    setLoading(false);
                    String name = response.optString("name", "N/A");
                    if ("null".equals(name)) name = "N/A";
                    String bio = response.optString("bio", "No bio");
                    if ("null".equals(bio)) bio = "No bio";
                    int publicRepos = response.optInt("public_repos", 0);
                    int followers = response.optInt("followers", 0);
                    String avatarUrl = response.optString("avatar_url", "");
                    if ("null".equals(avatarUrl)) avatarUrl = "";

                    db.addProfile("GitHub", username, response.toString());

                    Intent intent = new Intent(this, ProfileActivity.class);
                    intent.putExtra("PLATFORM_NAME", "GitHub");
                    intent.putExtra("USERNAME", username);
                    intent.putExtra("NAME", name);
                    intent.putExtra("BIO", bio);
                    intent.putExtra("PUBLIC_REPOS", publicRepos);
                    intent.putExtra("FOLLOWERS", followers);
                    intent.putExtra("AVATAR_URL", avatarUrl);
                    startActivity(intent);
                    finish();
                },
                error -> {
                    setLoading(false);
                    Log.e(TAG, "GitHub API error: " + error);
                    Toast.makeText(this, "GitHub user not found or network error", Toast.LENGTH_SHORT).show();
                });
        request.setRetryPolicy(new DefaultRetryPolicy(7000, 1, 1f));
        requestQueue.add(request);
    }

    private void fetchLeetCodeProfile(String username) {
        setLoading(true);
        String url = "https://leetcode.com/graphql";
        try {
            JSONObject variables = new JSONObject();
            variables.put("username", username);

            JSONObject requestBody = new JSONObject();
            requestBody.put("query", "query getUserProfile($username: String!) {" +
                    "matchedUser(username: $username) {" +
                    "username profile { realName ranking } " +
                    "submitStats { acSubmissionNum { difficulty count } }" +
                    "}}");
            requestBody.put("variables", variables);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, requestBody,
                    response -> {
                        setLoading(false);
                        try {
                            JSONObject data = response.optJSONObject("data");
                            if (data == null) throw new JSONException("Missing data");
                            JSONObject matchedUser = data.optJSONObject("matchedUser");
                            if (matchedUser == null) throw new JSONException("User not found");

                            JSONObject profile = matchedUser.optJSONObject("profile");
                            String realName = profile != null ? profile.optString("realName", "N/A") : "N/A";
                            if (realName.isEmpty() || "null".equals(realName)) realName = "N/A";
                            int ranking = profile != null ? profile.optInt("ranking", 0) : 0;

                            int totalSolved = 0, easySolved = 0, mediumSolved = 0, hardSolved = 0;
                            JSONObject submitStats = matchedUser.optJSONObject("submitStats");
                            JSONArray acArr = submitStats != null ? submitStats.optJSONArray("acSubmissionNum") : null;
                            if (acArr != null) {
                                for (int i = 0; i < acArr.length(); i++) {
                                    JSONObject stat = acArr.getJSONObject(i);
                                    String diff = stat.optString("difficulty");
                                    int count = stat.optInt("count", 0);
                                    switch (diff) {
                                        case "All":
                                            totalSolved = count;
                                            break;
                                        case "Easy":
                                            easySolved = count;
                                            break;
                                        case "Medium":
                                            mediumSolved = count;
                                            break;
                                        case "Hard":
                                            hardSolved = count;
                                            break;
                                    }
                                }
                            }

                            JSONObject profileData = new JSONObject();
                            profileData.put("realName", realName);
                            profileData.put("totalSolved", totalSolved);
                            profileData.put("easySolved", easySolved);
                            profileData.put("mediumSolved", mediumSolved);
                            profileData.put("hardSolved", hardSolved);
                            profileData.put("ranking", ranking);
                            db.addProfile("LeetCode", username, profileData.toString());

                            Intent intent = new Intent(this, ProfileActivity.class);
                            intent.putExtra("PLATFORM_NAME", "LeetCode");
                            intent.putExtra("USERNAME", username);
                            intent.putExtra("REAL_NAME", realName);
                            intent.putExtra("TOTAL_SOLVED", totalSolved);
                            intent.putExtra("EASY_SOLVED", easySolved);
                            intent.putExtra("MEDIUM_SOLVED", mediumSolved);
                            intent.putExtra("HARD_SOLVED", hardSolved);
                            intent.putExtra("RANKING", ranking);
                            startActivity(intent);
                            finish();
                        } catch (Exception e) {
                            Log.e(TAG, "LeetCode parse error", e);
                            Toast.makeText(this, "LeetCode user not found or unavailable", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        setLoading(false);
                        Log.e(TAG, "LeetCode API error: " + error);
                        Toast.makeText(this, "LeetCode lookup failed. Check connection.", Toast.LENGTH_SHORT).show();
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");
                    return headers;
                }
            };
            request.setRetryPolicy(new DefaultRetryPolicy(7000, 1, 1f));
            requestQueue.add(request);
        } catch (JSONException e) {
            setLoading(false);
            Toast.makeText(this, "Error preparing request", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveBookmarkOnlyProfile(String username) {
        JSONObject data = new JSONObject();
        try {
            data.put("mode", "bookmark");
            data.put("profileUrl", Coding.profileUrlFor(platformName, username));
        } catch (JSONException ignored) {
        }
        db.addProfile(platformName, username, data.toString());
        Toast.makeText(this, platformName + " handle saved! Opening profile options.", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra("PLATFORM_NAME", platformName);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (requestQueue != null) requestQueue.cancelAll(r -> true);
        if (db != null) db.close();
        super.onDestroy();
    }
}
