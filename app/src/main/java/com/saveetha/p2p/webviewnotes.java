package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class webviewnotes extends AppCompatActivity implements NoteRecyclerAdapter.OnNoteClickListener {

    private NoteRecyclerAdapter adapter;
    private DatabaseHelper databaseHelper;
    private List<Note> allNotes = new ArrayList<>();
    private ChipGroup filterChipGroup;
    private EditText searchNotesEdit;
    private TextView emptyNotesText;
    private String selectedFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.webviewnotes);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Notes & Study Review");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        View contentContainer = findViewById(R.id.contentContainer);
        RecyclerView noteRecyclerView = findViewById(R.id.noteRecyclerView);
        FloatingActionButton newNoteButton = findViewById(R.id.newNoteButton);
        searchNotesEdit = findViewById(R.id.searchNotesEdit);
        filterChipGroup = findViewById(R.id.filterChipGroup);
        emptyNotesText = findViewById(R.id.emptyNotesText);

        InsetsHelper.applyTopBarAndContentInsets(toolbar, contentContainer, false);
        InsetsHelper.applyMarginInsets(newNoteButton, false);

        databaseHelper = new DatabaseHelper(this);

        adapter = new NoteRecyclerAdapter(this, new ArrayList<>(), this);
        noteRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        noteRecyclerView.setAdapter(adapter);

        searchNotesEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        newNoteButton.setOnClickListener(view ->
                startActivity(new Intent(webviewnotes.this, NoteDetailActivity.class)));

        reloadNotes();
    }

    private void reloadNotes() {
        allNotes = databaseHelper.getAllNotes();
        rebuildChips();
        applyFilter();
    }

    private void rebuildChips() {
        Set<String> filters = new LinkedHashSet<>();
        filters.add("All");
        filters.add("Pinned");
        for (Note n : allNotes) {
            filters.add(n.getSubject());
        }
        if (!filters.contains(selectedFilter)) {
            selectedFilter = "All";
        }

        filterChipGroup.removeAllViews();
        for (String label : filters) {
            Chip chip = new Chip(this);
            chip.setText(label);
            chip.setCheckable(true);
            chip.setChecked(label.equals(selectedFilter));
            chip.setOnClickListener(v -> {
                selectedFilter = label;
                applyFilter();
            });
            filterChipGroup.addView(chip);
        }
    }

    private void applyFilter() {
        String query = searchNotesEdit.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Note> filtered = new ArrayList<>();
        for (Note n : allNotes) {
            boolean matchesFilter = "All".equals(selectedFilter)
                    || ("Pinned".equals(selectedFilter) && n.isPinned())
                    || n.getSubject().equalsIgnoreCase(selectedFilter);
            boolean matchesQuery = query.isEmpty()
                    || n.getHeading().toLowerCase(Locale.ROOT).contains(query)
                    || n.getDetails().toLowerCase(Locale.ROOT).contains(query)
                    || n.getSubject().toLowerCase(Locale.ROOT).contains(query);
            if (matchesFilter && matchesQuery) {
                filtered.add(n);
            }
        }
        adapter.updateNotes(filtered);
        emptyNotesText.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(webviewnotes.this, NoteDetailActivity.class);
        intent.putExtra("noteId", note.getId());
        startActivity(intent);
    }

    @Override
    public void onNoteLongClick(Note note) {
        String pinOption = note.isPinned() ? "Unpin Note" : "Pin to Top";
        String[] options = {pinOption, "Share Note", "Delete Note"};
        new AlertDialog.Builder(this)
                .setTitle(note.getHeading())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        databaseHelper.setNotePinned(note.getId(), !note.isPinned());
                        reloadNotes();
                    } else if (which == 1) {
                        shareNote(note);
                    } else if (which == 2) {
                        deleteNoteWithUndo(note);
                    }
                })
                .show();
    }

    private void deleteNoteWithUndo(Note note) {
        databaseHelper.deleteNoteById(note.getId());
        reloadNotes();
        Snackbar.make(findViewById(R.id.noteRecyclerView), "Note deleted", Snackbar.LENGTH_LONG)
                .setAction("Undo", v -> {
                    databaseHelper.insertNote(note.getHeading(), note.getDetails(),
                            note.getSubject(), note.isPinned());
                    reloadNotes();
                    Toast.makeText(this, "Note restored", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void shareNote(Note note) {
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, note.getHeading());
        share.putExtra(Intent.EXTRA_TEXT,
                note.getHeading() + " [" + note.getSubject() + "]\n\n" + note.getDetails());
        startActivity(Intent.createChooser(share, "Share note"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadNotes();
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }
}
