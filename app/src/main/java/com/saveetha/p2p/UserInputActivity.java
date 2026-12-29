package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Arrays;

public class UserInputActivity extends AppCompatActivity {
    private static final String TAG = "UserInputActivity";
    private TextView platformNameTextView;
    private TextInputEditText userInputEditText;
    private MaterialButton searchButton;
    private String platformName;
    private RequestQueue requestQueue;
    private DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeLightBars(this);
        setContentView(R.layout.activity_user_input);
        InsetsHelper.applySystemBarInsets(findViewById(R.id.root), true);

        // Initialize UI elements
        platformNameTextView = findViewById(R.id.platformNameTextView);
        userInputEditText = findViewById(R.id.userInputEditText);
        searchButton = findViewById(R.id.searchButton);

        // Initialize Database and Volley
        db = new DatabaseHandler(this);
        requestQueue = Volley.newRequestQueue(this);

        // Get platform name from intent
        platformName = getIntent().getStringExtra("PLATFORM_NAME");
        if (platformName == null || !Arrays.asList("GitHub", "LeetCode", "GeeksforGeeks", "Coding Ninjas").contains(platformName)) {
            Log.e(TAG, "Invalid platform name: " + platformName);
            Toast.makeText(this, "Invalid platform", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        platformNameTextView.setText(platformName);
        userInputEditText.setHint("Enter " + platformName + " Username");

        // Search button click listener
        searchButton.setOnClickListener(v -> {
            String username = userInputEditText.getText().toString().trim();
            if (!username.isEmpty()) {
                Log.d(TAG, "Search clicked for platform: " + platformName + ", username: " + username);
                if (platformName.equals("GitHub")) {
                    fetchGitHubProfile(username);
                } else if (platformName.equals("LeetCode")) {
                    fetchLeetCodeProfile(username);
                } else if (platformName.equals("GeeksforGeeks")) {
                    fetchGeeksforGeeksProfile(username);
                } else if (platformName.equals("Coding Ninjas")) {
                    fetchCodingNinjasProfile(username);
                }
            } else {
                Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchGitHubProfile(String username) {
        Log.d(TAG, "Fetching GitHub profile for: " + username);
        String url = "https://api.github.com/users/" + username;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        String name = response.optString("name", "N/A");
                        String bio = response.optString("bio", "No bio");
                        int publicRepos = response.optInt("public_repos", 0);
                        String avatarUrl = response.optString("avatar_url", "");
                        db.addProfile("GitHub", username, response.toString());
                        Intent intent = new Intent(this, ProfileActivity.class);
                        intent.putExtra("PLATFORM_NAME", "GitHub");
                        intent.putExtra("USERNAME", username);
                        intent.putExtra("NAME", name);
                        intent.putExtra("BIO", bio);
                        intent.putExtra("PUBLIC_REPOS", publicRepos);
                        intent.putExtra("AVATAR_URL", avatarUrl);
                        startActivity(intent);
                        finish();
                        Log.d(TAG, "GitHub profile fetched");
                    } catch (Exception e) {
                        Log.e(TAG, "GitHub error: " + e.getMessage());
                        Toast.makeText(this, "GitHub user not found", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "GitHub API error: " + error.toString());
                    Toast.makeText(this, "GitHub user not found", Toast.LENGTH_SHORT).show();
                });
        requestQueue.add(request);
    }

    private void fetchLeetCodeProfile(String username) {
        Log.d(TAG, "Fetching LeetCode profile for: " + username);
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
                        try {
                            JSONObject data = response.optJSONObject("data");
                            if (data == null) throw new Exception("No 'data' field in response");

                            JSONObject matchedUser = data.optJSONObject("matchedUser");
                            if (matchedUser == null) throw new Exception("User not found");

                            JSONObject profile = matchedUser.optJSONObject("profile");
                            String realName = profile != null ? profile.optString("realName", "N/A") : "N/A";
                            int ranking = profile != null ? profile.optInt("ranking", 0) : 0;

                            JSONObject submitStats = matchedUser.optJSONObject("submitStats");
                            JSONArray acSubmissionArray = submitStats != null
                                    ? submitStats.optJSONArray("acSubmissionNum")
                                    : null;

                            int totalSolved = 0, easySolved = 0, mediumSolved = 0, hardSolved = 0;

                            if (acSubmissionArray != null) {
                                for (int i = 0; i < acSubmissionArray.length(); i++) {
                                    JSONObject stat = acSubmissionArray.getJSONObject(i);
                                    String difficulty = stat.optString("difficulty");
                                    int count = stat.optInt("count", 0);

                                    switch (difficulty) {
                                        case "All": totalSolved = count; break;
                                        case "Easy": easySolved = count; break;
                                        case "Medium": mediumSolved = count; break;
                                        case "Hard": hardSolved = count; break;
                                    }
                                }
                            }

                            // Fake acceptance rate (LeetCode doesn't provide it)
                            float acceptanceRate = totalSolved > 0
                                    ? (float) totalSolved / (totalSolved + 100) * 100
                                    : 0.0f;

                            // Save to DB
                            JSONObject profileData = new JSONObject();
                            profileData.put("realName", realName);
                            profileData.put("totalSolved", totalSolved);
                            profileData.put("easySolved", easySolved);
                            profileData.put("mediumSolved", mediumSolved);
                            profileData.put("hardSolved", hardSolved);
                            profileData.put("acceptanceRate", acceptanceRate);
                            profileData.put("ranking", ranking);
                            db.addProfile("LeetCode", username, profileData.toString());

                            // Send to next screen
                            Intent intent = new Intent(this, ProfileActivity.class);
                            intent.putExtra("PLATFORM_NAME", "LeetCode");
                            intent.putExtra("USERNAME", username);
                            intent.putExtra("REAL_NAME", realName);
                            intent.putExtra("TOTAL_SOLVED", totalSolved);
                            intent.putExtra("EASY_SOLVED", easySolved);
                            intent.putExtra("MEDIUM_SOLVED", mediumSolved);
                            intent.putExtra("HARD_SOLVED", hardSolved);
                            intent.putExtra("ACCEPTANCE_RATE", acceptanceRate);
                            intent.putExtra("RANKING", ranking);
                            startActivity(intent);
                            finish();
                            Log.d(TAG, "LeetCode profile fetched");

                        } catch (Exception e) {
                            Log.e(TAG, "LeetCode parsing error: " + e.getMessage());
                            Toast.makeText(this, "LeetCode user not found or error in data", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        Log.e(TAG, "LeetCode API error: " + error.toString());
                        Toast.makeText(this, "LeetCode user not found or network error", Toast.LENGTH_SHORT).show();
                    }) {
                @Override
                public java.util.Map<String, String> getHeaders() {
                    java.util.Map<String, String> headers = new java.util.HashMap<>();
                    headers.put("Content-Type", "application/json");
                    headers.put("Accept", "application/json");
                    return headers;
                }
            };

            requestQueue.add(request);

        } catch (Exception e) {
            Log.e(TAG, "LeetCode request setup error: " + e.getMessage());
            Toast.makeText(this, "Unexpected error while preparing request", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchGeeksforGeeksProfile(String username) {
        Log.d(TAG, "Fetching GeeksforGeeks profile for: " + username);
        Toast.makeText(this, "Real API for GeeksforGeeks not available. Showing demo data.", Toast.LENGTH_SHORT).show();

        int overallCodingScore = 0;
        int totalProblemsSolved = 0;
        int articlesPublished = 0;

        JSONObject profileData = new JSONObject();
        try {
            profileData.put("overallCodingScore", overallCodingScore);
            profileData.put("totalProblemsSolved", totalProblemsSolved);
            profileData.put("articlesPublished", articlesPublished);
            Log.d(TAG, "GFG profile data JSON created: " + profileData.toString());

            db.addProfile("GeeksforGeeks", username, profileData.toString());
            Log.d(TAG, "GFG profile added to database");

            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("PLATFORM_NAME", "GeeksforGeeks");
            intent.putExtra("USERNAME", username);
            intent.putExtra("OVERALL_CODING_SCORE", overallCodingScore);
            intent.putExtra("TOTAL_PROBLEMS_SOLVED", totalProblemsSolved);
            intent.putExtra("ARTICLES_PUBLISHED", articlesPublished);
            startActivity(intent);
            Log.d(TAG, "ProfileActivity intent started for GFG");

            finish();
            Log.d(TAG, "UserInputActivity finished for GFG");
        } catch (Exception e) {
            Log.e(TAG, "GeeksforGeeks error: " + e.getMessage(), e);
            Toast.makeText(this, "Error processing GeeksforGeeks profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void fetchCodingNinjasProfile(String username) {
        Toast.makeText(this, "Real API for Coding Ninjas not available. Showing demo data.", Toast.LENGTH_SHORT).show();

        String level = "Not Available";
        int problemsSolved = 0;
        int contestsParticipated = 0;

        JSONObject profileData = new JSONObject();
        try {
            profileData.put("level", level);
            profileData.put("problemsSolved", problemsSolved);
            profileData.put("contestsParticipated", contestsParticipated);

            db.addProfile("Coding Ninjas", username, profileData.toString());

            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("PLATFORM_NAME", "Coding Ninjas");
            intent.putExtra("USERNAME", username);
            intent.putExtra("LEVEL", level);
            intent.putExtra("PROBLEMS_SOLVED", problemsSolved);
            intent.putExtra("CONTESTS_PARTICIPATED", contestsParticipated);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Coding Ninjas error: " + e.getMessage());
        }
    }


}