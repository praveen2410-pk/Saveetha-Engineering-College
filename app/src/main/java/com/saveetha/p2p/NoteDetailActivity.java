package com.saveetha.p2p;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class NoteDetailActivity extends AppCompatActivity {

    private static final String[] TAG_SUGGESTIONS = {
            "General", "DSA", "DBMS", "OS", "CN", "AI/ML", "Exam", "Lab", "Placement"
    };

    private EditText noteHeadingEditText;
    private EditText noteSubjectEditText;
    private EditText noteDetailsEditText;
    private long noteId;
    private boolean pinned = false;
    private String initialHeading = "";
    private String initialSubject = "General";
    private String initialDetails = "";
    private boolean initialPinned = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_note_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        noteId = getIntent().getLongExtra("noteId", -1);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(noteId == -1 ? "New Note" : "Edit Note");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentContainer), true);
        InsetsHelper.applyMarginInsets(findViewById(R.id.saveNoteButton), true);

        noteHeadingEditText = findViewById(R.id.noteHeadingEditText);
        noteSubjectEditText = findViewById(R.id.noteSubjectEditText);
        noteDetailsEditText = findViewById(R.id.noteDetailsEditText);
        ChipGroup suggestionsGroup = findViewById(R.id.subjectSuggestionsGroup);
        FloatingActionButton saveNoteButton = findViewById(R.id.saveNoteButton);

        for (String tag : TAG_SUGGESTIONS) {
            Chip chip = new Chip(this);
            chip.setText(tag);
            chip.setOnClickListener(v -> noteSubjectEditText.setText(tag));
            suggestionsGroup.addView(chip);
        }

        if (noteId != -1) {
            loadNoteDetails(noteId);
        } else {
            noteSubjectEditText.setText("General");
        }

        saveNoteButton.setOnClickListener(view -> saveNote());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (hasUnsavedChanges()) {
                    new AlertDialog.Builder(NoteDetailActivity.this)
                            .setTitle("Discard changes?")
                            .setMessage("You have unsaved edits in this note.")
                            .setPositiveButton("Save", (d, w) -> saveNote())
                            .setNegativeButton("Discard", (d, w) -> finish())
                            .setNeutralButton("Keep editing", null)
                            .show();
                } else {
                    finish();
                }
            }
        });
    }

    private boolean hasUnsavedChanges() {
        String h = noteHeadingEditText.getText().toString();
        String s = noteSubjectEditText.getText().toString().trim();
        if (s.isEmpty()) s = "General";
        String d = noteDetailsEditText.getText().toString();
        return !h.equals(initialHeading)
                || !s.equals(initialSubject)
                || !d.equals(initialDetails)
                || pinned != initialPinned;
    }

    private void loadNoteDetails(long id) {
        try (DatabaseHelper databaseHelper = new DatabaseHelper(this)) {
            Note note = databaseHelper.getNoteById(id);
            if (note != null) {
                initialHeading = note.getHeading();
                initialSubject = note.getSubject();
                initialDetails = note.getDetails();
                initialPinned = note.isPinned();
                pinned = note.isPinned();

                noteHeadingEditText.setText(initialHeading);
                noteSubjectEditText.setText(initialSubject);
                noteDetailsEditText.setText(initialDetails);
                invalidateOptionsMenu();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_note_detail, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem pinItem = menu.findItem(R.id.action_toggle_pin);
        if (pinItem != null) {
            pinItem.setTitle(pinned ? "Unpin Note" : "Pin Note");
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_study_review) {
            showStudyReview();
            return true;
        } else if (id == R.id.action_toggle_pin) {
            pinned = !pinned;
            invalidateOptionsMenu();
            Toast.makeText(this, pinned ? "Note pinned (save to keep)" : "Unpinned (save to keep)",
                    Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_insert_checklist) {
            int pos = Math.max(0, noteDetailsEditText.getSelectionStart());
            String prefix = (pos > 0 && noteDetailsEditText.getText().charAt(pos - 1) != '\n') ? "\n☐ " : "☐ ";
            noteDetailsEditText.getText().insert(pos, prefix);
            return true;
        } else if (id == R.id.action_copy_note) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(
                        noteHeadingEditText.getText().toString(),
                        formatNoteText()));
                Toast.makeText(this, "Copied note", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.action_share_note) {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, noteHeadingEditText.getText().toString());
            share.putExtra(Intent.EXTRA_TEXT, formatNoteText());
            startActivity(Intent.createChooser(share, "Share note"));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showStudyReview() {
        String heading = noteHeadingEditText.getText().toString();
        String details = noteDetailsEditText.getText().toString();
        StudyHelper.StudyReport report = StudyHelper.analyze(heading, details);

        if (report.wordCount == 0) {
            Toast.makeText(this, "Write some notes first to generate a study review.", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Words: ").append(report.wordCount)
                .append("  •  ~").append(report.readingMinutes).append(" min read\n\n");

        sb.append("Key Points (Offline Extraction):\n");
        for (String pt : report.keyPoints) {
            sb.append("• ").append(pt).append("\n");
        }

        if (!report.flashcards.isEmpty()) {
            sb.append("\nDetected Flashcards (").append(report.flashcards.size()).append("):\n");
            for (StudyHelper.Flashcard card : report.flashcards) {
                sb.append("Q: ").append(card.front).append("\nA: ").append(card.back).append("\n\n");
            }
        } else {
            sb.append("\nTip: Write lines like \"Deadlock: Process waits forever\" to auto-create flashcards.");
        }

        new AlertDialog.Builder(this)
                .setTitle("Offline Study Review")
                .setMessage(sb.toString().trim())
                .setPositiveButton("Done", null)
                .setNeutralButton("Share", (d, w) -> {
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("text/plain");
                    share.putExtra(Intent.EXTRA_TEXT, sb.toString().trim());
                    startActivity(Intent.createChooser(share, "Share study review"));
                })
                .show();
    }

    private String formatNoteText() {
        String heading = noteHeadingEditText.getText().toString().trim();
        String subject = noteSubjectEditText.getText().toString().trim();
        String details = noteDetailsEditText.getText().toString().trim();
        return heading + (subject.isEmpty() ? "" : " [" + subject + "]") + "\n\n" + details;
    }

    private void saveNote() {
        String heading = noteHeadingEditText.getText().toString().trim();
        String subject = noteSubjectEditText.getText().toString().trim();
        String details = noteDetailsEditText.getText().toString();

        if (TextUtils.isEmpty(heading)) {
            Toast.makeText(this, "Please enter a heading", Toast.LENGTH_SHORT).show();
            return;
        }

        try (DatabaseHelper databaseHelper = new DatabaseHelper(this)) {
            if (noteId == -1) {
                long newNoteId = databaseHelper.insertNote(heading, details, subject, pinned);
                if (newNoteId != -1) {
                    Toast.makeText(this, "Note saved", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error saving note", Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                boolean updated = databaseHelper.updateNote(noteId, heading, details, subject, pinned);
                if (updated) {
                    Toast.makeText(this, "Note updated", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating note", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }
        finish();
    }
}
