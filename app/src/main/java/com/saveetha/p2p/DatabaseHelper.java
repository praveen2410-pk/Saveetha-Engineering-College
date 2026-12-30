package com.saveetha.p2p;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Local SQLite helper for student notes. Uses non-destructive migrations so existing notes are preserved.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 3;

    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_HEADING = "heading";
    public static final String COLUMN_DETAILS = "details";
    public static final String COLUMN_CREATED_DATE = "created_date";
    public static final String COLUMN_SUBJECT = "subject";
    public static final String COLUMN_PINNED = "pinned";
    public static final String COLUMN_UPDATED_DATE = "updated_date";

    private static final String TABLE_CREATE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NOTES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_HEADING + " TEXT, " +
                    COLUMN_DETAILS + " TEXT, " +
                    COLUMN_CREATED_DATE + " INTEGER, " +
                    COLUMN_SUBJECT + " TEXT DEFAULT 'General', " +
                    COLUMN_PINNED + " INTEGER DEFAULT 0, " +
                    COLUMN_UPDATED_DATE + " INTEGER DEFAULT 0);";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Never drop user notes on upgrade: add any missing columns safely.
        ensureColumnExists(db, TABLE_NOTES, COLUMN_CREATED_DATE, "INTEGER DEFAULT 0");
        ensureColumnExists(db, TABLE_NOTES, COLUMN_SUBJECT, "TEXT DEFAULT 'General'");
        ensureColumnExists(db, TABLE_NOTES, COLUMN_PINNED, "INTEGER DEFAULT 0");
        ensureColumnExists(db, TABLE_NOTES, COLUMN_UPDATED_DATE, "INTEGER DEFAULT 0");
        if (oldVersion < 3) {
            db.execSQL("UPDATE " + TABLE_NOTES + " SET " + COLUMN_UPDATED_DATE + " = " + COLUMN_CREATED_DATE
                    + " WHERE " + COLUMN_UPDATED_DATE + " IS NULL OR " + COLUMN_UPDATED_DATE + " = 0");
        }
    }

    static void ensureColumnExists(SQLiteDatabase db, String table, String column, String definition) {
        boolean exists = false;
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            int nameIdx = cursor.getColumnIndex("name");
            while (cursor.moveToNext()) {
                if (nameIdx >= 0 && column.equalsIgnoreCase(cursor.getString(nameIdx))) {
                    exists = true;
                    break;
                }
            }
        } catch (SQLException e) {
            Log.e(TAG, "Failed checking column " + column, e);
        }
        if (!exists) {
            try {
                db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
            } catch (SQLException e) {
                Log.e(TAG, "Failed adding column " + column, e);
            }
        }
    }

    public long insertNote(String heading, String details) {
        return insertNote(heading, details, "General", false);
    }

    public long insertNote(String heading, String details, String subject, boolean pinned) {
        long now = System.currentTimeMillis();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HEADING, heading);
        values.put(COLUMN_DETAILS, details);
        values.put(COLUMN_CREATED_DATE, now);
        values.put(COLUMN_UPDATED_DATE, now);
        values.put(COLUMN_SUBJECT, normalizeSubject(subject));
        values.put(COLUMN_PINNED, pinned ? 1 : 0);

        try {
            return getWritableDatabase().insert(TABLE_NOTES, null, values);
        } catch (SQLException e) {
            Log.e(TAG, "insertNote failed", e);
            return -1;
        }
    }

    public boolean updateNote(long noteId, String heading, String details) {
        Note existing = getNoteById(noteId);
        String subject = existing != null ? existing.getSubject() : "General";
        boolean pinned = existing != null && existing.isPinned();
        return updateNote(noteId, heading, details, subject, pinned);
    }

    public boolean updateNote(long noteId, String heading, String details, String subject, boolean pinned) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_HEADING, heading);
        values.put(COLUMN_DETAILS, details);
        values.put(COLUMN_SUBJECT, normalizeSubject(subject));
        values.put(COLUMN_PINNED, pinned ? 1 : 0);
        values.put(COLUMN_UPDATED_DATE, System.currentTimeMillis());

        try {
            int rows = getWritableDatabase().update(
                    TABLE_NOTES,
                    values,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(noteId)}
            );
            return rows > 0;
        } catch (SQLException e) {
            Log.e(TAG, "updateNote failed", e);
            return false;
        }
    }

    public boolean setNotePinned(long noteId, boolean pinned) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_PINNED, pinned ? 1 : 0);
        try {
            int rows = getWritableDatabase().update(
                    TABLE_NOTES,
                    values,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(noteId)}
            );
            return rows > 0;
        } catch (SQLException e) {
            Log.e(TAG, "setNotePinned failed", e);
            return false;
        }
    }

    public void deleteNoteById(long noteId) {
        try {
            getWritableDatabase().delete(
                    TABLE_NOTES,
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(noteId)}
            );
        } catch (SQLException e) {
            Log.e(TAG, "deleteNoteById failed", e);
        }
    }

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        String orderBy = COLUMN_PINNED + " DESC, " + COLUMN_UPDATED_DATE + " DESC, " + COLUMN_ID + " DESC";
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_NOTES,
                new String[]{
                        COLUMN_ID, COLUMN_HEADING, COLUMN_DETAILS,
                        COLUMN_CREATED_DATE, COLUMN_SUBJECT, COLUMN_PINNED, COLUMN_UPDATED_DATE
                },
                null,
                null,
                null,
                null,
                orderBy
        )) {
            while (cursor.moveToNext()) {
                notes.add(readNote(cursor));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAllNotes failed", e);
        }
        return notes;
    }

    public Note getNoteById(long noteId) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_NOTES,
                new String[]{
                        COLUMN_ID, COLUMN_HEADING, COLUMN_DETAILS,
                        COLUMN_CREATED_DATE, COLUMN_SUBJECT, COLUMN_PINNED, COLUMN_UPDATED_DATE
                },
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(noteId)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return readNote(cursor);
            }
        } catch (SQLException e) {
            Log.e(TAG, "getNoteById failed", e);
        }
        return null;
    }

    public int getNotesCount() {
        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_NOTES, null)) {
            if (cursor.moveToFirst()) return cursor.getInt(0);
        } catch (SQLException e) {
            Log.e(TAG, "getNotesCount failed", e);
        }
        return 0;
    }

    private static Note readNote(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String heading = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HEADING));
        String details = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DETAILS));
        long createdMillis = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CREATED_DATE));
        String subject = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SUBJECT));
        boolean pinned = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PINNED)) == 1;
        long updatedMillis = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_UPDATED_DATE));
        if (updatedMillis <= 0) updatedMillis = createdMillis;
        return new Note(id, heading, details, new Date(updatedMillis > 0 ? updatedMillis : System.currentTimeMillis()),
                subject, pinned, updatedMillis);
    }

    private static String normalizeSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            return "General";
        }
        return subject.trim();
    }
}
