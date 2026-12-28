package com.saveetha.p2p;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHandler extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "CodingProfiles.db";
    private static final int DATABASE_VERSION = 2; // Incremented from 1 to 2
    private static final String TABLE_PROFILES = "profiles";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_PLATFORM = "platform";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PROFILE_DATA = "profile_data";

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PROFILES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_PLATFORM + " TEXT, " +
                COLUMN_USERNAME + " TEXT, " +
                COLUMN_PROFILE_DATA + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add profile_data column for version 2
            db.execSQL("ALTER TABLE " + TABLE_PROFILES + " ADD COLUMN " + COLUMN_PROFILE_DATA + " TEXT");
        }
        // Future migrations can be added here
    }

    // Add or update a platform-username pair with profile data
    public void addProfile(String platform, String username, String profileData) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PLATFORM, platform);
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PROFILE_DATA, profileData);

        // Check if platform already exists
        Cursor cursor = db.query(TABLE_PROFILES, new String[]{COLUMN_ID},
                COLUMN_PLATFORM + "=?", new String[]{platform},
                null, null, null);
        if (cursor.moveToFirst()) {
            // Update existing entry
            db.update(TABLE_PROFILES, values, COLUMN_PLATFORM + "=?", new String[]{platform});
        } else {
            // Insert new entry
            db.insert(TABLE_PROFILES, null, values);
        }
        cursor.close();
        db.close();
    }

    // Get username for a platform
    public String getUsername(String platform) {
        SQLiteDatabase db = this.getReadableDatabase();
        String username = null;
        Cursor cursor = db.query(TABLE_PROFILES, new String[]{COLUMN_USERNAME},
                COLUMN_PLATFORM + "=?", new String[]{platform},
                null, null, null);
        if (cursor.moveToFirst()) {
            username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME));
        }
        cursor.close();
        db.close();
        return username;
    }

    // Get profile data for a platform
    public String getProfileData(String platform) {
        SQLiteDatabase db = this.getReadableDatabase();
        String profileData = null;
        Cursor cursor = db.query(TABLE_PROFILES, new String[]{COLUMN_PROFILE_DATA},
                COLUMN_PLATFORM + "=?", new String[]{platform},
                null, null, null);
        if (cursor.moveToFirst()) {
            profileData = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROFILE_DATA));
        }
        cursor.close();
        db.close();
        return profileData;
    }

    // Delete a platform's username
    public void deleteProfile(String platform) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PROFILES, COLUMN_PLATFORM + "=?", new String[]{platform});
        db.close();
    }
}