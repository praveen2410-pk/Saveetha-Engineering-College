package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;


import java.util.List;

public class webviewnotes extends AppCompatActivity implements NoteRecyclerAdapter.OnNoteClickListener {

    private RecyclerView noteRecyclerView;
    private FloatingActionButton newNoteButton;
    private NoteRecyclerAdapter adapter;
    private DatabaseHelper databaseHelper;
    private List<Note> notes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.webviewnotes);

        // Initialize RecyclerView, FloatingActionButton, and DatabaseHelper
        noteRecyclerView = findViewById(R.id.noteRecyclerView);
        newNoteButton = findViewById(R.id.newNoteButton);
        databaseHelper = new DatabaseHelper(this);

        // Fetch notes from database and set up RecyclerView
        notes = fetchNotesFromDatabase();
        adapter = new NoteRecyclerAdapter(this, notes, this);
        noteRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        noteRecyclerView.setAdapter(adapter);

        // Listener to add new note
        newNoteButton.setOnClickListener(view -> {
            Intent intent = new Intent(webviewnotes.this, NoteDetailActivity.class);
            startActivity(intent);
        });
    }

    // Fetch notes from the database
    private List<Note> fetchNotesFromDatabase() {
        return databaseHelper.getAllNotes();
    }

    // Handle single click on a note to open its details
    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(webviewnotes.this, NoteDetailActivity.class);
        intent.putExtra("noteId", note.getId());
        startActivity(intent);
    }

    // Handle long-click on a note to delete it
    @Override
    public void onNoteLongClick(Note note) {
        // Show confirmation dialog before deleting
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    // If user confirms, delete the note
                    databaseHelper.deleteNoteById(note.getId()); // Delete from database

                    // Fetch the updated list of notes and update the RecyclerView
                    List<Note> updatedNotes = fetchNotesFromDatabase(); // Fetch updated notes
                    adapter.updateNotes(updatedNotes); // Update the RecyclerView with the new notes list

                    Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Reload notes from the database
        notes = fetchNotesFromDatabase();

        // Update the adapter with the new notes list
        if (adapter != null) {
            adapter.updateNotes(notes);
        }
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(webviewnotes.this, dash.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT); // Bring MainActivity to the front
        startActivity(intent);
        finish(); // Finish the current activity to avoid stacking
    }





}
