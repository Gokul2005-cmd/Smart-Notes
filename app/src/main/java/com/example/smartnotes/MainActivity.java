package com.example.smartnotes;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ExtendedFloatingActionButton btnAdd;
    RecyclerView recyclerNotes;
    View txtEmptyState;  // Changed from TextView to View (it's a LinearLayout in XML)
    ArrayList<Note> notes;
    NoteAdapter adapter;

    static final int ADD_NOTE_REQUEST = 1;
    static final int EDIT_NOTE_REQUEST = 2;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_main);

            // Initialize views with null checks
            btnAdd = findViewById(R.id.btnAdd);
            recyclerNotes = findViewById(R.id.recyclerNotes);
            txtEmptyState = findViewById(R.id.txtEmptyState);

            // Check if views are found
            if (btnAdd == null || recyclerNotes == null) {
                Toast.makeText(this, "Error: Views not found. Check layout file.", Toast.LENGTH_LONG).show();
                return;
            }

            sharedPreferences = getSharedPreferences("notes_db", MODE_PRIVATE);

            notes = loadNotes();

            adapter = new NoteAdapter(notes, new NoteAdapter.OnNoteClickListener() {
                @Override
                public void onNoteClick(Note note, int position) {
                    // Open note for editing
                    try {
                        Intent intent = new Intent(MainActivity.this, AddNoteActivity.class);
                        intent.putExtra("note_id", note.getId());
                        intent.putExtra("note_title", note.getTitle());
                        intent.putExtra("note_text", note.getText());
                        intent.putExtra("position", position);
                        startActivityForResult(intent, EDIT_NOTE_REQUEST);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Error opening note", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                }

                @Override
                public void onNoteLongClick(Note note, int position) {
                    // Delete note
                    try {
                        notes.remove(position);
                        adapter.notifyItemRemoved(position);
                        saveNotes();
                        updateEmptyState();
                        Toast.makeText(MainActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Error deleting note", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                }
            });

            recyclerNotes.setLayoutManager(new LinearLayoutManager(this));
            recyclerNotes.setAdapter(adapter);

            btnAdd.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(MainActivity.this, AddNoteActivity.class);
                    startActivityForResult(intent, ADD_NOTE_REQUEST);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Error opening add note", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            });

            updateEmptyState();

        } catch (Exception e) {
            Toast.makeText(this, "Error initializing app: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        try {
            if (resultCode == RESULT_OK && data != null) {
                String noteTitle = data.getStringExtra("note_title");
                String noteText = data.getStringExtra("note_text");

                if (requestCode == ADD_NOTE_REQUEST) {
                    // Create new note
                    Note newNote = new Note(noteTitle != null ? noteTitle : "Untitled",
                            noteText != null ? noteText : "");
                    notes.add(0, newNote);
                    adapter.notifyItemInserted(0);
                    recyclerNotes.scrollToPosition(0);
                    saveNotes();
                    updateEmptyState();
                } else if (requestCode == EDIT_NOTE_REQUEST) {
                    // Update existing note
                    int position = data.getIntExtra("position", -1);
                    if (position != -1 && position < notes.size()) {
                        Note note = notes.get(position);
                        note.setTitle(noteTitle != null ? noteTitle : "Untitled");
                        note.setText(noteText != null ? noteText : "");
                        note.setTimestamp(System.currentTimeMillis());
                        adapter.notifyItemChanged(position);
                        saveNotes();
                    }
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error processing note", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void saveNotes() {
        try {
            JSONArray jsonArray = new JSONArray();
            for (Note note : notes) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id", note.getId());
                jsonObject.put("title", note.getTitle());
                jsonObject.put("text", note.getText());
                jsonObject.put("timestamp", note.getTimestamp());
                jsonArray.put(jsonObject);
            }
            sharedPreferences.edit()
                    .putString("notes", jsonArray.toString())
                    .apply();
        } catch (Exception e) {
            Toast.makeText(this, "Error saving notes", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private ArrayList<Note> loadNotes() {
        ArrayList<Note> list = new ArrayList<>();
        try {
            String savedNotes = sharedPreferences.getString("notes", null);

            if (savedNotes != null) {
                JSONArray jsonArray = new JSONArray(savedNotes);
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String id = jsonObject.getString("id");
                    String title = jsonObject.getString("title");
                    String text = jsonObject.getString("text");
                    long timestamp = jsonObject.getLong("timestamp");
                    list.add(new Note(id, title, text, timestamp));
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading notes", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
        return list;
    }

    private void updateEmptyState() {
        try {
            if (txtEmptyState != null) {
                if (notes.isEmpty()) {
                    txtEmptyState.setVisibility(View.VISIBLE);
                    recyclerNotes.setVisibility(View.GONE);
                } else {
                    txtEmptyState.setVisibility(View.GONE);
                    recyclerNotes.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}