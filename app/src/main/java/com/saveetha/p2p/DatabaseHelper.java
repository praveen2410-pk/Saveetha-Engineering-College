package com.saveetha.p2p;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 2; // Incremented version

    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_HEADING = "heading";
    public static final String COLUMN_DETAILS = "details";
    public static final String COLUMN_CREATED_DATE = "created_date"; // New column for date

    // Updated table creation query to include the created_date column
    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_NOTES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_HEADING + " TEXT, " +
                    COLUMN_DETAILS + " TEXT, " +
                    COLUMN_CREATED_DATE + " INTEGER);"; // Store date as timestamp

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle database upgrade
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    public long insertNote(String heading, String details) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HEADING, heading);
        values.put(COLUMN_DETAILS, details);
        values.put(COLUMN_CREATED_DATE, System.currentTimeMillis()); // Insert current timestamp

        long newRowId = -1;
        try {
            newRowId = db.insert(TABLE_NOTES, null, values);
        } catch (SQLException e) {
            // Handle exception
        } finally {
            db.close();
        }

        return newRowId;
    }

    public boolean updateNote(long noteId, String heading, String details) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_HEADING, heading);
        values.put(COLUMN_DETAILS, details);

        int rowsAffected = -1;
        try {
            rowsAffected = db.update(TABLE_NOTES, values, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(noteId)});
        } catch (SQLException e) {
            // Handle exception
        } finally {
            db.close();
        }

        return rowsAffected > 0;
    }

    public void deleteNoteById(long noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int deletedRows = db.delete(TABLE_NOTES, COLUMN_ID + " = ?",
                    new String[]{String.valueOf(noteId)});
            if (deletedRows > 0) {
                // Note deleted successfully
            }
        } catch (SQLException e) {
            // Handle exception
        } finally {
            db.close();
        }
    }

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            Cursor cursor = db.query(
                    TABLE_NOTES,
                    new String[]{COLUMN_ID, COLUMN_HEADING, COLUMN_DETAILS, COLUMN_CREATED_DATE},
                    null,
                    null,
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    @SuppressLint("Range") long id = cursor.getLong(cursor.getColumnIndex(COLUMN_ID));
                    @SuppressLint("Range") String heading = cursor.getString(cursor.getColumnIndex(COLUMN_HEADING));
                    @SuppressLint("Range") String details = cursor.getString(cursor.getColumnIndex(COLUMN_DETAILS));
                    @SuppressLint("Range") long createdDateMillis = cursor.getLong(cursor.getColumnIndex(COLUMN_CREATED_DATE));

                    // Convert timestamp to Date
                    Date createdDate = new Date(createdDateMillis);

                    // Instantiate Note with the correct constructor
                    Note note = new Note(id, heading, details, createdDate);
                    notes.add(note);
                } while (cursor.moveToNext());

                cursor.close();
            }
        } catch (SQLException e) {
            // Handle exception
        } finally {
            db.close();
        }

        return notes;
    }

    public Note getNoteById(long noteId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Note note = null;

        try {
            Cursor cursor = db.query(
                    TABLE_NOTES,
                    new String[]{COLUMN_ID, COLUMN_HEADING, COLUMN_DETAILS, COLUMN_CREATED_DATE},
                    COLUMN_ID + " = ?",
                    new String[]{String.valueOf(noteId)},
                    null,
                    null,
                    null
            );

            if (cursor != null && cursor.moveToFirst()) {
                @SuppressLint("Range") long id = cursor.getLong(cursor.getColumnIndex(COLUMN_ID));
                @SuppressLint("Range") String heading = cursor.getString(cursor.getColumnIndex(COLUMN_HEADING));
                @SuppressLint("Range") String details = cursor.getString(cursor.getColumnIndex(COLUMN_DETAILS));
                @SuppressLint("Range") long createdDateMillis = cursor.getLong(cursor.getColumnIndex(COLUMN_CREATED_DATE));

                // Convert timestamp to Date
                Date createdDate = new Date(createdDateMillis);

                // Instantiate Note with the correct constructor
                note = new Note(id, heading, details, createdDate);

                cursor.close();
            }
        } catch (SQLException e) {
            // Handle exception
        } finally {
            db.close();
        }

        return note;
    }
}
