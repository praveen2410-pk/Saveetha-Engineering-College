package com.saveetha.p2p;

import android.content.Context;
import android.content.SharedPreferences;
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
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AppConfigManager {
    private static final String TAG = "AppConfigManager";
    private static final String PREFS_NAME = "app_config_prefs";
    private static final String KEY_ETAG = "etag";
    private static final String KEY_LAST_CHECKED_MS = "last_checked_ms";
    private static final String KEY_CONTENT_HASH = "content_hash";
    private static final String CACHE_FILE_NAME = "app-config-remote.json";
    private static final String TEMP_CACHE_FILE_NAME = "app-config-remote.json.tmp";
    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int READ_TIMEOUT_MS = 10000;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "app-config-refresh");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile Handler mainHandler;
    private static final AtomicBoolean REFRESH_IN_FLIGHT = new AtomicBoolean(false);

    public interface OnConfigUpdatedListener {
        void onConfigUpdated(AppConfig newConfig);
    }

    private AppConfigManager() {
    }

    public static AppConfig loadActiveConfig(Context context) {
        Context appContext = context.getApplicationContext();
        File cacheFile = getCacheFile(appContext);
        if (cacheFile.exists()) {
            try {
                String cachedJson = readFileUtf8(cacheFile, AppConfig.MAX_REMOTE_CONFIG_BYTES);
                return AppConfig.validateForRemoteUpdate(cachedJson);
            } catch (IOException | JSONException e) {
                Log.w(TAG, "Cached remote config invalid; clearing and falling back to assets", e);
                clearCache(appContext);
            }
        }
        return AppConfig.loadFromAssets(appContext);
    }

    public static void refreshIfDue(Context context, OnConfigUpdatedListener listener) {
        Context appContext = context.getApplicationContext();
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long lastChecked = prefs.getLong(KEY_LAST_CHECKED_MS, 0L);

        if (!shouldFetch(now, lastChecked, AppConfig.DEFAULT_REFRESH_INTERVAL_MS)) {
            return;
        }
        if (!REFRESH_IN_FLIGHT.compareAndSet(false, true)) {
            return;
        }

        EXECUTOR.execute(() -> {
            try {
                AppConfig updated = fetchAndCache(appContext, prefs);
                if (updated != null && listener != null) {
                    postToMain(() -> listener.onConfigUpdated(updated));
                }
            } finally {
                REFRESH_IN_FLIGHT.set(false);
            }
        });
    }

    private static void postToMain(Runnable action) {
        Handler handler = mainHandler;
        if (handler == null) {
            synchronized (AppConfigManager.class) {
                handler = mainHandler;
                if (handler == null) {
                    handler = new Handler(Looper.getMainLooper());
                    mainHandler = handler;
                }
            }
        }
        handler.post(action);
    }

    static boolean shouldFetch(long nowMs, long lastCheckedMs, long intervalMs) {
        if (lastCheckedMs <= 0L) return true;
        if (nowMs < lastCheckedMs) return true; // Clock moved backwards
        return (nowMs - lastCheckedMs) >= intervalMs;
    }

    static String computeSha256(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static AppConfig fetchAndCache(Context appContext, SharedPreferences prefs) {
        HttpURLConnection connection = null;
        try {
            URL url = URI.create(AppConfig.REMOTE_CONFIG_URL).toURL();
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/json");

            File cacheFile = getCacheFile(appContext);
            String savedEtag = prefs.getString(KEY_ETAG, null);
            if (cacheFile.exists() && savedEtag != null && !savedEtag.isEmpty()) {
                connection.setRequestProperty("If-None-Match", savedEtag);
            }

            int status = connection.getResponseCode();
            long now = System.currentTimeMillis();

            if (status == HttpURLConnection.HTTP_NOT_MODIFIED) {
                prefs.edit().putLong(KEY_LAST_CHECKED_MS, now).apply();
                return null;
            }

            if (status != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "Remote config returned HTTP " + status);
                return null;
            }

            String body = readStreamUtf8(connection.getInputStream(), AppConfig.MAX_REMOTE_CONFIG_BYTES);
            AppConfig validated = AppConfig.validateForRemoteUpdate(body);

            String newHash = computeSha256(body);
            String activeHash = getActiveContentHash(appContext, prefs, cacheFile);
            String newEtag = connection.getHeaderField("ETag");

            if (newHash.equals(activeHash) && cacheFile.exists()) {
                SharedPreferences.Editor editor = prefs.edit().putLong(KEY_LAST_CHECKED_MS, now);
                if (newEtag != null && !newEtag.isEmpty()) {
                    editor.putString(KEY_ETAG, newEtag);
                }
                editor.apply();
                return null;
            }

            if (!writeCacheAtomically(appContext, body)) {
                Log.w(TAG, "Failed to persist remote config cache");
                return null;
            }

            SharedPreferences.Editor editor = prefs.edit()
                    .putLong(KEY_LAST_CHECKED_MS, now)
                    .putString(KEY_CONTENT_HASH, newHash);
            if (newEtag != null && !newEtag.isEmpty()) {
                editor.putString(KEY_ETAG, newEtag);
            } else {
                editor.remove(KEY_ETAG);
            }
            editor.apply();

            // Skip UI refresh if the first-ever downloaded file is identical to the bundled asset
            if (!newHash.equals(activeHash)) {
                return validated;
            }
            return null;
        } catch (JSONException e) {
            Log.w(TAG, "Remote config rejected due to invalid format/schema", e);
            // Record check timestamp so a broken remote file isn't re-fetched on every launch
            prefs.edit().putLong(KEY_LAST_CHECKED_MS, System.currentTimeMillis()).apply();
            return null;
        } catch (IOException e) {
            Log.d(TAG, "Remote config fetch skipped/failed: " + e.getMessage());
            // Do not update last_checked_ms so next launch retries once back online
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String getActiveContentHash(Context appContext, SharedPreferences prefs, File cacheFile) {
        if (cacheFile.exists()) {
            String savedHash = prefs.getString(KEY_CONTENT_HASH, null);
            if (savedHash != null && !savedHash.isEmpty()) {
                return savedHash;
            }
            try {
                return computeSha256(readFileUtf8(cacheFile, AppConfig.MAX_REMOTE_CONFIG_BYTES));
            } catch (IOException ignored) {
                return "";
            }
        }
        try {
            return computeSha256(AppConfig.readAssetJson(appContext));
        } catch (IOException e) {
            return "";
        }
    }

    private static boolean writeCacheAtomically(Context appContext, String json) {
        File dir = appContext.getFilesDir();
        File tempFile = new File(dir, TEMP_CACHE_FILE_NAME);
        File targetFile = new File(dir, CACHE_FILE_NAME);
        try (FileOutputStream fos = new FileOutputStream(tempFile, false)) {
            fos.write(json.getBytes(StandardCharsets.UTF_8));
            fos.flush();
            fos.getFD().sync();
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
            return false;
        }
        if (targetFile.exists() && !targetFile.delete()) {
            // Attempt rename anyway on POSIX filesystems where rename atomically replaces
            Log.w(TAG, "Could not delete previous cache file before rename");
        }
        if (!tempFile.renameTo(targetFile)) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
            return false;
        }
        return true;
    }

    private static void clearCache(Context appContext) {
        File cacheFile = getCacheFile(appContext);
        if (cacheFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            cacheFile.delete();
        }
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_ETAG)
                .remove(KEY_CONTENT_HASH)
                .apply();
    }

    private static File getCacheFile(Context appContext) {
        return new File(appContext.getFilesDir(), CACHE_FILE_NAME);
    }

    private static String readFileUtf8(File file, int maxBytes) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            return readStreamUtf8(fis, maxBytes);
        }
    }

    private static String readStreamUtf8(InputStream is, int maxBytes) throws IOException {
        try (InputStream input = is; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int total = 0;
            int read;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (total > maxBytes) {
                    throw new IOException("Config payload exceeds " + maxBytes + " bytes");
                }
                out.write(buffer, 0, read);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }
}
