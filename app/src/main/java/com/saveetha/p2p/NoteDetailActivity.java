package com.saveetha.p2p;


import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class NoteDetailActivity extends AppCompatActivity {

    private EditText noteHeadingEditText;
    private EditText noteDetailsEditText;
    private long noteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_note_detail);
        InsetsHelper.applyTopBarAndContentInsets(findViewById(R.id.toolbar), findViewById(R.id.contentContainer), true);
        InsetsHelper.applyMarginInsets(findViewById(R.id.saveNoteButton), true);

        noteHeadingEditText = findViewById(R.id.noteHeadingEditText);
        noteDetailsEditText = findViewById(R.id.noteDetailsEditText);
        FloatingActionButton saveNoteButton = findViewById(R.id.saveNoteButton);

        noteId = getIntent().getLongExtra("noteId", -1);
        if (noteId != -1) {
            loadNoteDetails(noteId);
        }

        saveNoteButton.setOnClickListener(view -> saveNote());
    }

    private void loadNoteDetails(long noteId) {
        try (DatabaseHelper databaseHelper = new DatabaseHelper(this)) {
            Note note = databaseHelper.getNoteById(noteId);
            if (note != null) {
                noteHeadingEditText.setText(note.getHeading());
                noteDetailsEditText.setText(note.getDetails());
            }
        }
    }

    private void saveNote() {
        String heading = noteHeadingEditText.getText().toString();
        String details = noteDetailsEditText.getText().toString();

        if (TextUtils.isEmpty(heading)) {
            Toast.makeText(this, "Please enter a heading", Toast.LENGTH_SHORT).show();
            return;
        }

        try (DatabaseHelper databaseHelper = new DatabaseHelper(this)) {
            if (noteId == -1) {
                long newNoteId = databaseHelper.insertNote(heading, details);
                if (newNoteId != -1) {
                    Toast.makeText(this, "Note saved successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error saving note", Toast.LENGTH_SHORT).show();
                }
            } else {
                boolean updated = databaseHelper.updateNote(noteId, heading, details);
                if (updated) {
                    Toast.makeText(this, "Note updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating note", Toast.LENGTH_SHORT).show();
                }
            }
        }

        startActivity(new Intent(this, webviewnotes.class));
        finish();
    }

}