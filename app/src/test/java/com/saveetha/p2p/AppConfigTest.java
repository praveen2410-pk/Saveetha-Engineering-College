package com.saveetha.p2p;

import org.json.JSONException;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AppConfigTest {

    @Test
    public void bundledAppConfigJsonIsValidAndHasAllUtilities() throws Exception {
        File configFile = new File("../app-config.json");
        if (!configFile.exists()) {
            configFile = new File("app-config.json");
        }
        assertTrue("app-config.json must exist", configFile.exists());
        String json = new String(Files.readAllBytes(configFile.toPath()), StandardCharsets.UTF_8);

        // Must pass BOTH v12 parsing and master remote validation
        AppConfig config = AppConfig.validateForRemoteUpdate(json);
        assertEquals(1, config.schemaVersion);
        assertTrue(config.configVersion >= 3);
        assertTrue(config.remoteConfigUrl.startsWith("https://"));
        assertFalse(config.cards.isEmpty());

        assertNotNull(config.findCardById("attendance"));
        assertNotNull(config.findCardById("timetable"));
        assertNotNull(config.findCardById("reminders"));
        assertNotNull(config.findCardById("bus"));
        assertNotNull(config.findCardById("hostel"));
        assertNotNull(config.findCardById("cgpa_calculator"));
        assertNotNull(config.findCardById("notes"));
        assertNotNull(config.findCardById("coding_profiles"));

        // Ask / Chat submenu (Chat with Student & Niaa Assistant via Chrome Custom Tabs)
        AppConfig.CardItem campusChat = config.findCardById("campus_chat");
        assertNotNull(campusChat);
        AppConfig.CardItem studentChat = config.findCardById("chat_with_student");
        assertNotNull(studentChat);
        assertEquals("custom_tab", studentChat.type);
        assertEquals("https://saveetha.ac.in/chat-with-student/", studentChat.url);
        AppConfig.CardItem niaa = config.findCardById("niaa_chatbot");
        assertNotNull(niaa);
        assertEquals("custom_tab", niaa.type);
        assertEquals("https://saveetha.ac.in/", niaa.url);

        // Nested LMS & booking cards found recursively
        AppConfig.CardItem seb = config.findCardById("seb_assessment");
        assertNotNull(seb);
        assertTrue(seb.enableCookies);
        assertTrue(seb.swipeRefresh);

        // Search finds nested cards
        List<AppConfig.CardItem> searchAi = config.searchAll("ai 2");
        assertEquals(1, searchAi.size());
        assertEquals("ai_2", searchAi.get(0).id);

        // Defaults enable cookies & zoom for all portals
        AppConfig.CardItem camu = config.findCardById("camu");
        assertNotNull(camu);
        assertTrue(camu.enableCookies);
        assertTrue(camu.swipeRefresh);
        assertTrue(camu.enableZoom);
    }

    @Test
    public void disabledCardsAreFilteredOut() throws Exception {
        String json = "{"
                + "\"schema_version\": 1,"
                + "\"config_version\": 3,"
                + "\"app\": {\"name\": \"Test\"},"
                + "\"cards\": ["
                + "{\"id\": \"a\", \"name\": \"Active\", \"type\": \"activity\", \"target\": \"notes\", \"enabled\": true},"
                + "{\"id\": \"b\", \"name\": \"Hidden\", \"type\": \"activity\", \"target\": \"bus\", \"enabled\": false}"
                + "]}";
        AppConfig config = AppConfig.validateForRemoteUpdate(json);
        assertEquals(1, config.cards.size());
        assertEquals("a", config.cards.get(0).id);
    }

    @Test(expected = JSONException.class)
    public void remoteValidationRejectsUnsupportedSchemaVersion() throws Exception {
        AppConfig.validateForRemoteUpdate(
                "{\"schema_version\":99,\"app\":{\"name\":\"A\"},\"cards\":[{\"id\":\"x\",\"name\":\"X\",\"type\":\"activity\",\"target\":\"notes\"}]}"
        );
    }

    @Test(expected = JSONException.class)
    public void remoteValidationRejectsDuplicateCardIds() throws Exception {
        AppConfig.validateForRemoteUpdate(
                "{\"schema_version\":1,\"app\":{\"name\":\"A\"},\"cards\":["
                        + "{\"id\":\"dup\",\"name\":\"One\",\"type\":\"activity\",\"target\":\"notes\"},"
                        + "{\"id\":\"dup\",\"name\":\"Two\",\"type\":\"activity\",\"target\":\"bus\"}"
                        + "]}"
        );
    }

    @Test
    public void remoteCacheVersionComparisonProtectsNewerBundledConfig() throws Exception {
        AppConfig v1 = AppConfig.fromJson("{\"config_version\":1,\"app\":{\"name\":\"A\"},\"cards\":[{\"id\":\"x\",\"name\":\"X\",\"type\":\"activity\",\"target\":\"notes\"}]}");
        AppConfig v2 = AppConfig.fromJson("{\"config_version\":2,\"app\":{\"name\":\"A\"},\"cards\":[{\"id\":\"x\",\"name\":\"X\",\"type\":\"activity\",\"target\":\"notes\"}]}");
        assertFalse(AppConfig.shouldUseCached(v1, v2));
        assertTrue(AppConfig.shouldUseCached(v2, v2));
        assertTrue(AppConfig.shouldUseCached(v2, v1));
    }

    @Test
    public void formatHelpersWorkCorrectly() {
        assertEquals("12:00 AM", TimetableActivity.formatTime(0));
        assertEquals("8:30 AM", TimetableActivity.formatTime(8 * 60 + 30));
        assertEquals("12:15 PM", TimetableActivity.formatTime(12 * 60 + 15));
        assertEquals("5:05 PM", TimetableActivity.formatTime(17 * 60 + 5));

        assertEquals("Passed", RemindersActivity.formatCountdown(-120_000L));
        assertEquals("Now!", RemindersActivity.formatCountdown(30_000L));
        assertEquals("In 45 min", RemindersActivity.formatCountdown(45 * 60_000L));
        assertEquals("In 2h 30m", RemindersActivity.formatCountdown(150 * 60_000L));
        assertEquals("In 1 day", RemindersActivity.formatCountdown(25 * 60 * 60_000L));
        assertEquals("In 3 days", RemindersActivity.formatCountdown(72 * 60 * 60_000L));
    }

    @Test
    public void departmentPinningMapping() {
        assertEquals("ai", StudentPrefs.codeForIndex(0));
        assertEquals("AI & DS", StudentPrefs.labelForCode("ai"));
        assertTrue(StudentPrefs.pinnedLmsIdsForDepartment("ai").contains("ai_2"));
        assertTrue(StudentPrefs.pinnedLmsIdsForDepartment("cse").contains("cse_2"));
        assertTrue(StudentPrefs.pinnedLmsIdsForDepartment("ece").contains("ece"));
        assertTrue(StudentPrefs.pinnedLmsIdsForDepartment("eee").contains("eee"));
        assertTrue(StudentPrefs.pinnedLmsIdsForDepartment("it").contains("it"));
        assertFalse(StudentPrefs.pinnedLmsIdsForDepartment("other").isEmpty());
    }
}
