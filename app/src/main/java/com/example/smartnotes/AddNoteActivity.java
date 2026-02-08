package com.example.smartnotes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class AddNoteActivity extends AppCompatActivity {

    EditText edtTitle, edtNote;
    MaterialButton btnSave;
    ImageButton btnBack;
    TextView txtHeader;

    boolean isEditMode = false;
    String noteId;
    int position;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        edtTitle = findViewById(R.id.edtTitle);
        edtNote = findViewById(R.id.edtNote);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        txtHeader = findViewById(R.id.txtHeader);

        // Check if we're editing an existing note
        Intent intent = getIntent();
        if (intent.hasExtra("note_id")) {
            isEditMode = true;
            noteId = intent.getStringExtra("note_id");
            String title = intent.getStringExtra("note_title");
            String text = intent.getStringExtra("note_text");
            position = intent.getIntExtra("position", -1);

            edtTitle.setText(title);
            edtNote.setText(text);
            txtHeader.setText("Edit Note");
            btnSave.setText("Update Note");
        }

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String noteTitle = edtTitle.getText().toString().trim();
            String noteText = edtNote.getText().toString().trim();

            // Validation
            if (noteTitle.isEmpty()) {
                edtTitle.setError("Title is required");
                edtTitle.requestFocus();
                return;
            }

            if (noteText.isEmpty()) {
                edtNote.setError("Note content is required");
                edtNote.requestFocus();
                return;
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("note_title", noteTitle);
            resultIntent.putExtra("note_text", noteText);

            if (isEditMode) {
                resultIntent.putExtra("position", position);
                Toast.makeText(this, "Note updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Note created successfully", Toast.LENGTH_SHORT).show();
            }

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}