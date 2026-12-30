package com.saveetha.p2p;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONException;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fetches and caches updated app-config.json from GitHub (or configured HTTPS URL)
 * so portal links and exam scheduler IDs can stay fresh without Play Store updates.
 */
public final class RemoteConfigManager {

    private static final String TAG = "RemoteConfigManager";
    private static final String CACHE_FILE_NAME = "remote-app-config.json";
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 5000;
    private static final int MAX_BYTES = 256 * 1024; // 256 KB safety limit
    private static final long MIN_REFRESH_INTERVAL_MS = 6L * 60L * 60L * 1000L; // 6 hours

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onComplete(boolean updated, String message, AppConfig config);
    }

    private RemoteConfigManager() {
    }

    public static AppConfig loadCached(Context context) {
        int currentVersion = getAppVersionCode(context);
        int cachedForVersion = StudentPrefs.getCachedConfigAppVersion(context);
        if (cachedForVersion > 0 && currentVersion > cachedForVersion) {
            return null;
        }
        File file = new File(context.getFilesDir(), CACHE_FILE_NAME);
        if (!file.exists() || file.length() == 0 || file.length() > MAX_BYTES) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            String json = readLimited(fis, MAX_BYTES);
            return AppConfig.fromJson(json);
        } catch (IOException | JSONException e) {
            Log.w(TAG, "Cached remote config invalid, ignoring", e);
            return null;
        }
    }

    public static void fetchIfNeeded(Context context, AppConfig currentConfig, boolean force, Callback callback) {
        if (currentConfig == null || currentConfig.remoteConfigUrl.isEmpty()
                || !currentConfig.remoteConfigUrl.startsWith("https://")) {
            if (callback != null) {
                MAIN.post(() -> callback.onComplete(false, "Remote updates not configured", currentConfig));
            }
            return;
        }

        long now = System.currentTimeMillis();
        long lastFetch = StudentPrefs.getLastConfigFetchMs(context);
        if (!force && (now - lastFetch) < MIN_REFRESH_INTERVAL_MS) {
            return;
        }

        Context appContext = context.getApplicationContext();
        String urlString = currentConfig.remoteConfigUrl;
        EXECUTOR.execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(urlString);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
                conn.setReadTimeout(READ_TIMEOUT_MS);
                conn.setRequestProperty("Accept", "application/json");
                conn.connect();

                int code = conn.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    postCallback(callback, false, "Already up to date (HTTP " + code + ")", currentConfig);
                    return;
                }

                String json;
                try (InputStream is = conn.getInputStream()) {
                    json = readLimited(is, MAX_BYTES);
                }

                AppConfig parsed = AppConfig.fromJson(json);
                AppConfig bundled = AppConfig.loadBundled(appContext);
                if (!AppConfig.shouldUseCached(parsed, bundled)) {
                    StudentPrefs.setLastConfigFetchMs(appContext, now);
                    postCallback(callback, false, "Links are already up to date", currentConfig);
                    return;
                }

                writeAtomically(new File(appContext.getFilesDir(), CACHE_FILE_NAME), json);
                StudentPrefs.setLastConfigFetchMs(appContext, now);
                StudentPrefs.setCachedConfigAppVersion(appContext, getAppVersionCode(appContext));
                postCallback(callback, true, "Portal links updated!", parsed);
            } catch (IOException | JSONException e) {
                Log.w(TAG, "Remote config fetch skipped: " + e.getMessage());
                postCallback(callback, false, "Could not reach updates server. Using offline links.", currentConfig);
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static void postCallback(Callback callback, boolean updated, String message, AppConfig config) {
        if (callback != null) {
            MAIN.post(() -> callback.onComplete(updated, message, config));
        }
    }

    private static String readLimited(InputStream is, int maxBytes) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int total = 0;
        int read;
        while ((read = is.read(buffer)) != -1) {
            total += read;
            if (total > maxBytes) {
                throw new IOException("Remote config exceeds " + maxBytes + " bytes");
            }
            out.write(buffer, 0, read);
        }
        return out.toString(StandardCharsets.UTF_8.name());
    }

    private static void writeAtomically(File target, String content) throws IOException {
        File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }
        if (target.exists() && !target.delete()) {
            Log.w(TAG, "Could not replace old cache file cleanly");
        }
        if (!tmp.renameTo(target)) {
            try (FileOutputStream fos = new FileOutputStream(target)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
            }
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    private static int getAppVersionCode(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                return (int) info.getLongVersionCode();
            }
            //noinspection deprecation
            return info.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            return 0;
        }
    }
}
