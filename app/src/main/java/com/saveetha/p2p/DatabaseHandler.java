package com.saveetha.p2p;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHandler";
    private static final String DATABASE_NAME = "CodingProfiles.db";
    private static final int DATABASE_VERSION = 3;
    private static final String TABLE_PROFILES = "profiles";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_PLATFORM = "platform";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PROFILE_DATA = "profile_data";
    private static final String COLUMN_UPDATED_AT = "updated_at";

    public static final class SavedProfile {
        public final String platform;
        public final String username;
        public final String profileData;
        public final long updatedAt;

        public SavedProfile(String platform, String username, String profileData, long updatedAt) {
            this.platform = platform;
            this.username = username;
            this.profileData = profileData != null ? profileData : "{}";
            this.updatedAt = updatedAt;
        }
    }

    public DatabaseHandler(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE IF NOT EXISTS " + TABLE_PROFILES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_PLATFORM + " TEXT, " +
                COLUMN_USERNAME + " TEXT, " +
                COLUMN_PROFILE_DATA + " TEXT, " +
                COLUMN_UPDATED_AT + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        DatabaseHelper.ensureColumnExists(db, TABLE_PROFILES, COLUMN_PROFILE_DATA, "TEXT");
        DatabaseHelper.ensureColumnExists(db, TABLE_PROFILES, COLUMN_UPDATED_AT, "INTEGER DEFAULT 0");
    }

    public void addProfile(String platform, String username, String profileData) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PLATFORM, platform);
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PROFILE_DATA, profileData);
        values.put(COLUMN_UPDATED_AT, System.currentTimeMillis());

        try (Cursor cursor = db.query(TABLE_PROFILES, new String[]{COLUMN_ID},
                COLUMN_PLATFORM + "=?", new String[]{platform},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                db.update(TABLE_PROFILES, values, COLUMN_PLATFORM + "=?", new String[]{platform});
            } else {
                db.insert(TABLE_PROFILES, null, values);
            }
        } catch (SQLException e) {
            Log.e(TAG, "addProfile failed", e);
        }
    }

    public String getUsername(String platform) {
        SavedProfile profile = getProfile(platform);
        return profile != null ? profile.username : null;
    }

    public String getProfileData(String platform) {
        SavedProfile profile = getProfile(platform);
        return profile != null ? profile.profileData : null;
    }

    public SavedProfile getProfile(String platform) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_PROFILES,
                new String[]{COLUMN_PLATFORM, COLUMN_USERNAME, COLUMN_PROFILE_DATA, COLUMN_UPDATED_AT},
                COLUMN_PLATFORM + "=?",
                new String[]{platform},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return readProfile(cursor);
            }
        } catch (SQLException e) {
            Log.e(TAG, "getProfile failed", e);
        }
        return null;
    }

    public List<SavedProfile> getAllProfiles() {
        List<SavedProfile> list = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_PROFILES,
                new String[]{COLUMN_PLATFORM, COLUMN_USERNAME, COLUMN_PROFILE_DATA, COLUMN_UPDATED_AT},
                null,
                null,
                null,
                null,
                COLUMN_UPDATED_AT + " DESC"
        )) {
            while (cursor.moveToNext()) {
                list.add(readProfile(cursor));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAllProfiles failed", e);
        }
        return list;
    }

    public void deleteProfile(String platform) {
        try {
            getWritableDatabase().delete(TABLE_PROFILES, COLUMN_PLATFORM + "=?", new String[]{platform});
        } catch (SQLException e) {
            Log.e(TAG, "deleteProfile failed", e);
        }
    }

    private static SavedProfile readProfile(Cursor cursor) {
        String platform = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PLATFORM));
        String username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME));
        String data = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROFILE_DATA));
        long updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_UPDATED_AT));
        return new SavedProfile(platform, username, data, updatedAt);
    }
}
