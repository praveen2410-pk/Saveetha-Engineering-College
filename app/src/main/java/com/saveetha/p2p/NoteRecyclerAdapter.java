package com.saveetha.p2p;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NoteRecyclerAdapter extends RecyclerView.Adapter<NoteRecyclerAdapter.NoteViewHolder> {

    private final Context context;
    private List<Note> notes; // List to hold notes
    private final OnNoteClickListener listener;

    // Interface to handle note click events
    public interface OnNoteClickListener {
        void onNoteClick(Note note);     // Handle single click
        void onNoteLongClick(Note note); // Handle long click
    }

    // Constructor
    public NoteRecyclerAdapter(Context context, List<Note> notes, OnNoteClickListener listener) {
        this.context = context;
        this.notes = new ArrayList<>(notes); // Initialize the notes list
        this.listener = listener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the note_item layout for each note
        View view = LayoutInflater.from(context).inflate(R.layout.note_item, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.noteTitleTextView.setText(note.getHeading()); // Set the note title
        holder.noteContentTextView.setText(note.getDetails()); // Set the note content
        holder.noteDateTextView.setText(note.getDate()); // Set the note date

        // Handle click and long-click events
        holder.itemView.setOnClickListener(v -> listener.onNoteClick(note));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onNoteLongClick(note);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }


    public void updateNotes(List<Note> updatedNotes) {
        this.notes.clear();              // Clear the existing notes
        this.notes.addAll(updatedNotes); // Add the new notes
        notifyDataSetChanged();          // Refresh the RecyclerView
    }

    // ViewHolder class to hold the views for each note item
    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView noteTitleTextView, noteContentTextView, noteDateTextView;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            noteTitleTextView = itemView.findViewById(R.id.noteTitleTextView);   // Initialize title TextView
            noteContentTextView = itemView.findViewById(R.id.noteContentTextView); // Initialize content TextView
            noteDateTextView = itemView.findViewById(R.id.noteDateTextView);    // Initialize date TextView
        }
    }

}
