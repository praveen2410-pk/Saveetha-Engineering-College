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
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class AppConfig {
    private static final String TAG = "AppConfig";
    public static final String CONFIG_FILE_NAME = "app-config.json";
    public static final String REMOTE_CONFIG_URL =
            "https://raw.githubusercontent.com/praveen2410-pk/Saveetha-Engineering-College/master/app-config.json";
    public static final int SUPPORTED_SCHEMA_VERSION = 1;
    public static final long DEFAULT_REFRESH_INTERVAL_MS = 6L * 60L * 60L * 1000L; // 6 hours
    public static final int MAX_REMOTE_CONFIG_BYTES = 1024 * 1024; // 1 MB

    private static final Set<String> VALID_CARD_TYPES = new HashSet<>(Arrays.asList(
            "webview", "custom_tab", "submenu", "activity", "dial", "external_url", "coming_soon"
    ));
    private static final Set<String> VALID_ACTIVITY_TARGETS = new HashSet<>(Arrays.asList(
            "cgpa_calculator", "notes", "coding_profiles",
            "attendance", "timetable", "reminders", "bus", "hostel"
    ));

    public final int schemaVersion;
    public final int configVersion;
    public final String remoteConfigUrl;
    public final String appName;
    public final String aboutUrl;
    public final String helpEmail;
    public final List<CardItem> cards;

    private AppConfig(
            int schemaVersion,
            int configVersion,
            String remoteConfigUrl,
            String appName,
            String aboutUrl,
            String helpEmail,
            List<CardItem> cards
    ) {
        this.schemaVersion = schemaVersion;
        this.configVersion = configVersion;
        this.remoteConfigUrl = remoteConfigUrl;
        this.appName = appName;
        this.aboutUrl = aboutUrl;
        this.helpEmail = helpEmail;
        this.cards = Collections.unmodifiableList(cards);
    }

    public static AppConfig load(Context context) {
        AppConfig bundled = loadBundled(context);
        AppConfig cached = RemoteConfigManager.loadCached(context);
        if (cached != null && shouldUseCached(cached, bundled)) {
            return cached;
        }
        return bundled;
    }

    static boolean shouldUseCached(AppConfig cached, AppConfig bundled) {
        if (cached == null || cached.cards.isEmpty()) return false;
        if (bundled == null || bundled.cards.isEmpty()) return true;
        return cached.configVersion >= bundled.configVersion;
    }

    public static AppConfig loadBundled(Context context) {
        return loadFromAssets(context);
    }

    public static AppConfig loadFromAssets(Context context) {
        try {
            String json = readAssetJson(context);
            return fromJson(json);
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Failed to load " + CONFIG_FILE_NAME, e);
            return new AppConfig(SUPPORTED_SCHEMA_VERSION, 0, "", "", "", "", Collections.emptyList());
        }
    }

    static String readAssetJson(Context context) throws IOException {
        try (InputStream is = context.getAssets().open(CONFIG_FILE_NAME);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        }
    }

    public static AppConfig fromJson(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        int schemaVersion = root.optInt("schema_version", SUPPORTED_SCHEMA_VERSION);
        return parseFromRoot(root, schemaVersion);
    }

    public static AppConfig validateForRemoteUpdate(String json) throws JSONException {
        if (json == null || json.trim().isEmpty()) {
            throw new JSONException("Config JSON is empty");
        }
        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_REMOTE_CONFIG_BYTES) {
            throw new JSONException("Config JSON exceeds maximum allowed size");
        }

        JSONObject root = new JSONObject(json);
        int schemaVersion = parseAndValidateSchemaVersion(root);

        if (root.has("app") && !root.isNull("app") && !(root.opt("app") instanceof JSONObject)) {
            throw new JSONException("'app' must be an object");
        }
        if (root.has("defaults") && !root.isNull("defaults") && !(root.opt("defaults") instanceof JSONObject)) {
            throw new JSONException("'defaults' must be an object");
        }

        JSONArray cardsArray = root.optJSONArray("cards");
        if (cardsArray == null || cardsArray.length() == 0) {
            throw new JSONException("'cards' must be a non-empty array");
        }

        Set<String> seenIds = new HashSet<>();
        validateCardArray(cardsArray, seenIds);

        AppConfig parsed = parseFromRoot(root, schemaVersion);
        if (parsed.cards.isEmpty()) {
            throw new JSONException("Config must contain at least one enabled card");
        }
        return parsed;
    }

    private static int parseAndValidateSchemaVersion(JSONObject root) throws JSONException {
        if (!root.has("schema_version") || root.isNull("schema_version")) {
            return SUPPORTED_SCHEMA_VERSION;
        }
        Object raw = root.get("schema_version");
        if (!(raw instanceof Number)) {
            throw new JSONException("'schema_version' must be an integer");
        }
        double asDouble = ((Number) raw).doubleValue();
        if (asDouble != Math.rint(asDouble)) {
            throw new JSONException("'schema_version' must be an integer");
        }
        int version = (int) asDouble;
        if (version < 1) {
            throw new JSONException("'schema_version' must be >= 1");
        }
        if (version > SUPPORTED_SCHEMA_VERSION) {
            throw new JSONException("Unsupported schema_version: " + version);
        }
        return version;
    }

    private static void validateCardArray(JSONArray array, Set<String> seenIds) throws JSONException {
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.optJSONObject(i);
            if (obj == null) {
                throw new JSONException("Card at index " + i + " must be an object");
            }
            String id = obj.optString("id", "").trim();
            String name = obj.optString("name", "").trim();
            String type = obj.optString("type", "").trim();
            if (id.isEmpty()) {
                throw new JSONException("Card at index " + i + " is missing 'id'");
            }
            if (!seenIds.add(id)) {
                throw new JSONException("Duplicate card id: " + id);
            }
            if (name.isEmpty()) {
                throw new JSONException("Card '" + id + "' is missing 'name'");
            }
            if (!VALID_CARD_TYPES.contains(type)) {
                throw new JSONException("Card '" + id + "' has unsupported type: " + type);
            }

            boolean enabled = obj.optBoolean("enabled", true);
            String lottieUrl = obj.optString("lottie_url", "").trim();
            if (!lottieUrl.isEmpty() && !isValidHttpUrl(lottieUrl)) {
                throw new JSONException("Card '" + id + "' has invalid lottie_url");
            }

            if (enabled) {
                switch (type) {
                    case "webview":
                    case "custom_tab":
                    case "external_url":
                        if (!isValidHttpUrl(obj.optString("url", "").trim())) {
                            throw new JSONException("Card '" + id + "' has invalid or missing URL");
                        }
                        break;
                    case "activity":
                        String target = obj.optString("target", "").trim();
                        if (!VALID_ACTIVITY_TARGETS.contains(target)) {
                            throw new JSONException("Card '" + id + "' has unsupported target: " + target);
                        }
                        break;
                    case "dial":
                        if (obj.optString("phone", "").trim().isEmpty()) {
                            throw new JSONException("Card '" + id + "' is missing 'phone'");
                        }
                        break;
                    case "submenu":
                        JSONArray items = obj.optJSONArray("items");
                        if (items == null) {
                            throw new JSONException("Submenu card '" + id + "' is missing 'items' array");
                        }
                        validateCardArray(items, seenIds);
                        break;
                    case "coming_soon":
                    default:
                        break;
                }
            } else if ("submenu".equals(type)) {
                JSONArray items = obj.optJSONArray("items");
                if (items != null) {
                    validateCardArray(items, seenIds);
                }
            }
        }
    }

    static boolean isValidHttpUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return false;
        }
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            return scheme != null && host != null && !host.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private static AppConfig parseFromRoot(JSONObject root, int schemaVersion) {
        int configVersion = root.optInt("config_version", 1);
        String remoteConfigUrl = root.optString("remote_config_url", "").trim();

        JSONObject appObj = root.optJSONObject("app");
        String appName = appObj != null ? appObj.optString("name", "") : root.optString("app_name", "");
        String aboutUrl = appObj != null ? appObj.optString("about_url", "") : root.optString("about_url", "");
        String helpEmail = appObj != null ? appObj.optString("help_email", "") : root.optString("help_email", "");

        JSONObject defaultsObj = root.optJSONObject("defaults");
        JSONObject defaultWebView = defaultsObj != null ? defaultsObj.optJSONObject("webview") : null;
        WebViewOptions baseOptions = WebViewOptions.fromJson(defaultWebView, WebViewOptions.DEFAULT);

        List<CardItem> cards = parseCards(root.optJSONArray("cards"), baseOptions);
        return new AppConfig(schemaVersion, configVersion, remoteConfigUrl, appName, aboutUrl, helpEmail, cards);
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

    public CardItem findCardById(String id) {
        if (id == null || id.isEmpty()) return null;
        return findCardRecursive(cards, id);
    }

    private static CardItem findCardRecursive(List<CardItem> list, String id) {
        for (CardItem item : list) {
            if (id.equals(item.id)) return item;
            CardItem nested = findCardRecursive(item.items, id);
            if (nested != null) return nested;
        }
        return null;
    }

    public List<CardItem> searchAll(String query) {
        if (query == null || query.trim().isEmpty()) {
            return cards;
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<CardItem> matches = new ArrayList<>();
        collectMatches(cards, needle, matches);
        return matches;
    }

    private static void collectMatches(List<CardItem> list, String needle, List<CardItem> out) {
        for (CardItem item : list) {
            if (item.name.toLowerCase(Locale.ROOT).contains(needle)
                    || item.id.toLowerCase(Locale.ROOT).contains(needle)) {
                out.add(item);
            }
            if (!item.items.isEmpty()) {
                collectMatches(item.items, needle, out);
            }
        }
    }

    public static final class WebViewOptions {
        public static final WebViewOptions DEFAULT = new WebViewOptions(
                true, true, true, false, false, false, true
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
