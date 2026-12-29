package com.saveetha.p2p;

import org.json.JSONException;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class AppConfigTest {

    @Test
    public void bundledAppConfigPassesRemoteValidation() throws Exception {
        byte[] bytes = Files.readAllBytes(Paths.get("../app-config.json"));
        String json = new String(bytes, StandardCharsets.UTF_8);

        AppConfig config = AppConfig.validateForRemoteUpdate(json);
        assertEquals(1, config.schemaVersion);
        assertEquals("Saveetha Engineering College", config.appName);
        assertFalse(config.cards.isEmpty());
    }

    @Test(expected = JSONException.class)
    public void rejectsUnsupportedFutureSchemaVersion() throws Exception {
        String json = "{"
                + "\"schema_version\": 2,"
                + "\"app\": {\"name\": \"Test\"},"
                + "\"cards\": [{\"id\": \"home\", \"name\": \"Home\", \"type\": \"webview\", \"url\": \"https://example.com\"}]"
                + "}";
        AppConfig.validateForRemoteUpdate(json);
    }

    @Test(expected = JSONException.class)
    public void rejectsEmptyCardsArray() throws Exception {
        String json = "{\"schema_version\": 1, \"app\": {\"name\": \"Test\"}, \"cards\": []}";
        AppConfig.validateForRemoteUpdate(json);
    }

    @Test(expected = JSONException.class)
    public void rejectsAllDisabledCards() throws Exception {
        String json = "{"
                + "\"schema_version\": 1,"
                + "\"app\": {\"name\": \"Test\"},"
                + "\"cards\": [{\"id\": \"home\", \"name\": \"Home\", \"type\": \"webview\", \"url\": \"https://example.com\", \"enabled\": false}]"
                + "}";
        AppConfig.validateForRemoteUpdate(json);
    }

    @Test(expected = JSONException.class)
    public void rejectsDuplicateCardIdsAcrossSubmenu() throws Exception {
        String json = "{"
                + "\"app\": {\"name\": \"Test\"},"
                + "\"cards\": ["
                + "  {\"id\": \"dup\", \"name\": \"One\", \"type\": \"coming_soon\"},"
                + "  {\"id\": \"menu\", \"name\": \"Menu\", \"type\": \"submenu\", \"items\": ["
                + "    {\"id\": \"dup\", \"name\": \"Two\", \"type\": \"coming_soon\"}"
                + "  ]}"
                + "]"
                + "}";
        AppConfig.validateForRemoteUpdate(json);
    }

    @Test(expected = JSONException.class)
    public void rejectsNonHttpWebViewUrl() throws Exception {
        String json = "{"
                + "\"app\": {\"name\": \"Test\"},"
                + "\"cards\": [{\"id\": \"bad\", \"name\": \"Bad\", \"type\": \"webview\", \"url\": \"javascript:alert(1)\"}]"
                + "}";
        AppConfig.validateForRemoteUpdate(json);
    }

    @Test
    public void acceptsValidConfigWithoutSchemaVersion() throws Exception {
        String json = "{"
                + "\"app\": {\"name\": \"Test\"},"
                + "\"cards\": [{\"id\": \"home\", \"name\": \"Home\", \"type\": \"webview\", \"url\": \"https://example.com\"}]"
                + "}";
        AppConfig config = AppConfig.validateForRemoteUpdate(json);
        assertEquals(AppConfig.SUPPORTED_SCHEMA_VERSION, config.schemaVersion);
        assertEquals(1, config.cards.size());
    }

    @Test
    public void shouldFetchRespectsCooldownAndClockChanges() {
        long sixHours = AppConfig.DEFAULT_REFRESH_INTERVAL_MS;
        long t0 = 1_000_000_000L;

        assertTrue(AppConfigManager.shouldFetch(t0, 0L, sixHours));
        assertFalse(AppConfigManager.shouldFetch(t0 + sixHours - 1L, t0, sixHours));
        assertTrue(AppConfigManager.shouldFetch(t0 + sixHours, t0, sixHours));
        assertTrue(AppConfigManager.shouldFetch(t0 - 1000L, t0, sixHours));
    }

    @Test
    public void sha256DetectsChanges() {
        String h1 = AppConfigManager.computeSha256("{\"a\":1}");
        String h2 = AppConfigManager.computeSha256("{\"a\":1}");
        String h3 = AppConfigManager.computeSha256("{\"a\":2}");
        assertEquals(h1, h2);
        assertNotEquals(h1, h3);
        assertEquals(64, h1.length());
    }

    @Test
    public void isValidHttpUrlChecksSchemeAndHost() {
        assertTrue(AppConfig.isValidHttpUrl("https://saveetha.ac.in/"));
        assertTrue(AppConfig.isValidHttpUrl("http://training.saveetha.in/"));
        assertFalse(AppConfig.isValidHttpUrl("ftp://example.com"));
        assertFalse(AppConfig.isValidHttpUrl("javascript:alert(1)"));
        assertFalse(AppConfig.isValidHttpUrl("https://"));
        assertFalse(AppConfig.isValidHttpUrl(""));
    }
}
