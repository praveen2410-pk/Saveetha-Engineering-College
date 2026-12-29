package com.saveetha.p2p;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class AppConfig {
    private static final String TAG = "AppConfig";
    public static final String CONFIG_FILE_NAME = "app-config.json";

    public final String appName;
    public final String aboutUrl;
    public final String helpEmail;
    public final List<CardItem> cards;

    private AppConfig(String appName, String aboutUrl, String helpEmail, List<CardItem> cards) {
        this.appName = appName;
        this.aboutUrl = aboutUrl;
        this.helpEmail = helpEmail;
        this.cards = Collections.unmodifiableList(cards);
    }

    public static AppConfig load(Context context) {
        try (InputStream is = context.getAssets().open(CONFIG_FILE_NAME);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return fromJson(sb.toString());
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Failed to load " + CONFIG_FILE_NAME, e);
            return new AppConfig("", "", "", Collections.emptyList());
        }
    }

    public static AppConfig fromJson(String json) throws JSONException {
        JSONObject root = new JSONObject(json);

        JSONObject appObj = root.optJSONObject("app");
        String appName = appObj != null ? appObj.optString("name", "") : root.optString("app_name", "");
        String aboutUrl = appObj != null ? appObj.optString("about_url", "") : root.optString("about_url", "");
        String helpEmail = appObj != null ? appObj.optString("help_email", "") : root.optString("help_email", "");

        JSONObject defaultsObj = root.optJSONObject("defaults");
        JSONObject defaultWebView = defaultsObj != null ? defaultsObj.optJSONObject("webview") : null;
        WebViewOptions baseOptions = WebViewOptions.fromJson(defaultWebView, WebViewOptions.DEFAULT);

        List<CardItem> cards = parseCards(root.optJSONArray("cards"), baseOptions);
        return new AppConfig(appName, aboutUrl, helpEmail, cards);
    }

    public static List<CardItem> parseCards(JSONArray array, WebViewOptions defaults) {
        if (array == null) {
            return Collections.emptyList();
        }
        List<CardItem> result = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj == null || !obj.optBoolean("enabled", true)) continue;
            result.add(CardItem.fromJson(obj, defaults));
        }
        return result;
    }

    public static final class WebViewOptions {
        public static final WebViewOptions DEFAULT = new WebViewOptions(
                false, false, false, false, false, false, true
        );

        public final boolean swipeRefresh;
        public final boolean enableCookies;
        public final boolean enableZoom;
        public final boolean noCache;
        public final boolean checkNetwork;
        public final boolean mixedContent;
        public final boolean allowHttp;

        private WebViewOptions(
                boolean swipeRefresh,
                boolean enableCookies,
                boolean enableZoom,
                boolean noCache,
                boolean checkNetwork,
                boolean mixedContent,
                boolean allowHttp
        ) {
            this.swipeRefresh = swipeRefresh;
            this.enableCookies = enableCookies;
            this.enableZoom = enableZoom;
            this.noCache = noCache;
            this.checkNetwork = checkNetwork;
            this.mixedContent = mixedContent;
            this.allowHttp = allowHttp;
        }

        public static WebViewOptions fromJson(JSONObject obj, WebViewOptions fallback) {
            if (obj == null) return fallback;
            return new WebViewOptions(
                    obj.optBoolean("swipe_refresh", fallback.swipeRefresh),
                    obj.optBoolean("enable_cookies", fallback.enableCookies),
                    obj.optBoolean("enable_zoom", fallback.enableZoom),
                    obj.optBoolean("no_cache", fallback.noCache),
                    obj.optBoolean("check_network", fallback.checkNetwork),
                    obj.optBoolean("mixed_content", fallback.mixedContent),
                    obj.optBoolean("allow_http", fallback.allowHttp)
            );
        }

        public JSONObject toJson() {
            JSONObject json = new JSONObject();
            try {
                json.put("swipe_refresh", swipeRefresh);
                json.put("enable_cookies", enableCookies);
                json.put("enable_zoom", enableZoom);
                json.put("no_cache", noCache);
                json.put("check_network", checkNetwork);
                json.put("mixed_content", mixedContent);
                json.put("allow_http", allowHttp);
            } catch (JSONException ignored) {
            }
            return json;
        }
    }

    public static final class CardItem {
        public final String id;
        public final String name;
        public final String icon;
        public final String type;
        public final String url;
        public final String target;
        public final String phone;
        public final String message;
        public final String headerIcon;
        public final String lottieUrl;
        public final boolean swipeRefresh;
        public final boolean enableCookies;
        public final boolean enableZoom;
        public final boolean noCache;
        public final boolean checkNetwork;
        public final boolean mixedContent;
        public final boolean allowHttp;
        public final String rawJson;
        public final List<CardItem> items;

        private CardItem(JSONObject obj, WebViewOptions defaults) {
            this.id = obj.optString("id", "");
            this.name = obj.optString("name", "");
            this.icon = obj.optString("icon", "");
            this.type = obj.optString("type", "webview");
            this.url = obj.optString("url", "");
            this.target = obj.optString("target", "");
            this.phone = obj.optString("phone", "");
            this.message = obj.optString("message", "Feature coming soon...");
            this.headerIcon = obj.optString("header_icon", this.icon);
            this.lottieUrl = obj.optString("lottie_url", "");

            // Support grouped "webview": { ... } overrides as well as legacy flat flags
            JSONObject nestedWebView = obj.optJSONObject("webview");
            WebViewOptions merged = nestedWebView != null
                    ? WebViewOptions.fromJson(nestedWebView, defaults)
                    : WebViewOptions.fromJson(obj, defaults);

            this.swipeRefresh = merged.swipeRefresh;
            this.enableCookies = merged.enableCookies;
            this.enableZoom = merged.enableZoom;
            this.noCache = merged.noCache;
            this.checkNetwork = merged.checkNetwork;
            this.mixedContent = merged.mixedContent;
            this.allowHttp = merged.allowHttp;

            this.items = Collections.unmodifiableList(parseCards(obj.optJSONArray("items"), defaults));

            JSONObject resolved = obj;
            try {
                resolved = new JSONObject(obj.toString());
                resolved.put("webview", merged.toJson());
                JSONArray resolvedItems = new JSONArray();
                for (CardItem child : this.items) {
                    resolvedItems.put(new JSONObject(child.rawJson));
                }
                if (resolvedItems.length() > 0) {
                    resolved.put("items", resolvedItems);
                }
            } catch (JSONException ignored) {
            }
            this.rawJson = resolved.toString();
        }

        public static CardItem fromJson(JSONObject obj, WebViewOptions defaults) {
            return new CardItem(obj, defaults);
        }

        public static CardItem fromJsonString(String json) {
            if (json == null || json.isEmpty()) return null;
            try {
                return new CardItem(new JSONObject(json), WebViewOptions.DEFAULT);
            } catch (JSONException e) {
                Log.e(TAG, "Invalid card JSON payload", e);
                return null;
            }
        }
    }
}
