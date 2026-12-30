package com.saveetha.p2p;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Login-free local student preferences for personalizing the dashboard and utility defaults.
 */
public final class StudentPrefs {

    private static final String PREFS_NAME = "saveetha_student_prefs";
    private static final String KEY_ONBOARDING_DONE = "onboarding_done";
    private static final String KEY_DEPT_CODE = "dept_code";
    private static final String KEY_YEAR = "year";
    private static final String KEY_TARGET_CGPA = "target_cgpa";
    private static final String KEY_ATTENDANCE_TARGET = "attendance_target";
    private static final String KEY_PINNED_BUS_ROUTE = "pinned_bus_route";
    private static final String KEY_HOSTEL_BLOCK = "hostel_block";
    private static final String KEY_HOSTEL_ROOM = "hostel_room";
    private static final String KEY_WARDEN_PHONE = "warden_phone";
    private static final String KEY_LAST_CONFIG_FETCH = "last_config_fetch_ms";
    private static final String KEY_CACHED_CONFIG_APP_VERSION = "cached_config_app_version";

    public static final String DEPT_AI = "ai";
    public static final String DEPT_CSE = "cse";
    public static final String DEPT_IT = "it";
    public static final String DEPT_ECE = "ece";
    public static final String DEPT_EEE = "eee";
    public static final String DEPT_OTHER = "other";

    private static final String[] DEPT_CODES = {
            DEPT_AI, DEPT_CSE, DEPT_IT, DEPT_ECE, DEPT_EEE, DEPT_OTHER
    };

    private static final String[] DEPT_LABELS = {
            "AI & DS", "CSE", "IT", "ECE", "EEE", "MECH / Civil / Other"
    };

    private StudentPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isOnboardingDone(Context context) {
        return prefs(context).getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public static void setOnboardingDone(Context context, boolean done) {
        prefs(context).edit().putBoolean(KEY_ONBOARDING_DONE, done).apply();
    }

    public static String getDepartmentCode(Context context) {
        return prefs(context).getString(KEY_DEPT_CODE, "");
    }

    public static void setDepartmentAndYear(Context context, String deptCode, int year) {
        int safeYear = Math.max(1, Math.min(4, year));
        prefs(context).edit()
                .putString(KEY_DEPT_CODE, deptCode != null ? deptCode : "")
                .putInt(KEY_YEAR, safeYear)
                .putBoolean(KEY_ONBOARDING_DONE, true)
                .apply();
    }

    public static int getYear(Context context) {
        return prefs(context).getInt(KEY_YEAR, 1);
    }

    public static float getTargetCgpa(Context context) {
        return prefs(context).getFloat(KEY_TARGET_CGPA, 8.5f);
    }

    public static void setTargetCgpa(Context context, float target) {
        float clamped = Math.max(0.0f, Math.min(10.0f, target));
        prefs(context).edit().putFloat(KEY_TARGET_CGPA, clamped).apply();
    }

    public static int getAttendanceTarget(Context context) {
        return prefs(context).getInt(KEY_ATTENDANCE_TARGET, 75);
    }

    public static void setAttendanceTarget(Context context, int targetPercent) {
        int clamped = Math.max(50, Math.min(100, targetPercent));
        prefs(context).edit().putInt(KEY_ATTENDANCE_TARGET, clamped).apply();
    }

    public static String getPinnedBusRoute(Context context) {
        return prefs(context).getString(KEY_PINNED_BUS_ROUTE, "");
    }

    public static void setPinnedBusRoute(Context context, String routeId) {
        prefs(context).edit().putString(KEY_PINNED_BUS_ROUTE, routeId != null ? routeId : "").apply();
    }

    public static String getHostelBlock(Context context) {
        return prefs(context).getString(KEY_HOSTEL_BLOCK, "");
    }

    public static String getHostelRoom(Context context) {
        return prefs(context).getString(KEY_HOSTEL_ROOM, "");
    }

    public static String getWardenPhone(Context context) {
        return prefs(context).getString(KEY_WARDEN_PHONE, "");
    }

    public static void setHostelDetails(Context context, String block, String room, String wardenPhone) {
        prefs(context).edit()
                .putString(KEY_HOSTEL_BLOCK, block != null ? block.trim() : "")
                .putString(KEY_HOSTEL_ROOM, room != null ? room.trim() : "")
                .putString(KEY_WARDEN_PHONE, wardenPhone != null ? wardenPhone.trim() : "")
                .apply();
    }

    public static long getLastConfigFetchMs(Context context) {
        return prefs(context).getLong(KEY_LAST_CONFIG_FETCH, 0L);
    }

    public static void setLastConfigFetchMs(Context context, long timeMs) {
        prefs(context).edit().putLong(KEY_LAST_CONFIG_FETCH, timeMs).apply();
    }

    public static int getCachedConfigAppVersion(Context context) {
        return prefs(context).getInt(KEY_CACHED_CONFIG_APP_VERSION, 0);
    }

    public static void setCachedConfigAppVersion(Context context, int versionCode) {
        prefs(context).edit().putInt(KEY_CACHED_CONFIG_APP_VERSION, versionCode).apply();
    }

    public static String codeForIndex(int index) {
        if (index < 0 || index >= DEPT_CODES.length) return DEPT_OTHER;
        return DEPT_CODES[index];
    }

    public static int indexForCode(String code) {
        for (int i = 0; i < DEPT_CODES.length; i++) {
            if (DEPT_CODES[i].equals(code)) return i;
        }
        return 0;
    }

    public static String labelForCode(String code) {
        if (code == null || code.isEmpty()) return "Set Dept";
        for (int i = 0; i < DEPT_CODES.length; i++) {
            if (DEPT_CODES[i].equals(code)) return DEPT_LABELS[i];
        }
        return "Other";
    }

    public static List<String> pinnedLmsIdsForDepartment(String deptCode) {
        if (deptCode == null) return Collections.emptyList();
        switch (deptCode) {
            case DEPT_AI:
                return Arrays.asList("ai_2", "ai");
            case DEPT_CSE:
                return Arrays.asList("cse_2", "cse");
            case DEPT_IT:
                return Collections.singletonList("it");
            case DEPT_ECE:
                return Collections.singletonList("ece");
            case DEPT_EEE:
                return Collections.singletonList("eee");
            default:
                return Arrays.asList("training", "programming");
        }
    }
}
