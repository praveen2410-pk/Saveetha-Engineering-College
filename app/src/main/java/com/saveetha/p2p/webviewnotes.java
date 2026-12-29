package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class webviewnotes extends AppCompatActivity implements NoteRecyclerAdapter.OnNoteClickListener {

    private NoteRecyclerAdapter adapter;
    private DatabaseHelper databaseHelper;
    private List<Note> notes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.webviewnotes);

        RecyclerView noteRecyclerView = findViewById(R.id.noteRecyclerView);
        FloatingActionButton newNoteButton = findViewById(R.id.newNoteButton);

        InsetsHelper.applyTopBarAndContentInsets(findViewById(R.id.toolbar), noteRecyclerView, false);
        InsetsHelper.applyMarginInsets(newNoteButton, false);

        databaseHelper = new DatabaseHelper(this);

        notes = fetchNotesFromDatabase();
        adapter = new NoteRecyclerAdapter(this, notes, this);
        noteRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        noteRecyclerView.setAdapter(adapter);

        newNoteButton.setOnClickListener(view ->
                startActivity(new Intent(webviewnotes.this, NoteDetailActivity.class)));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(webviewnotes.this, dash.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                finish();
            }
        });
    }

    private List<Note> fetchNotesFromDatabase() {
        return databaseHelper.getAllNotes();
    }

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(webviewnotes.this, NoteDetailActivity.class);
        intent.putExtra("noteId", note.getId());
        startActivity(intent);
    }

    @Override
    public void onNoteLongClick(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    databaseHelper.deleteNoteById(note.getId());
                    adapter.updateNotes(fetchNotesFromDatabase());
                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        notes = fetchNotesFromDatabase();
        if (adapter != null) {
            adapter.updateNotes(notes);
        }
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }
}
