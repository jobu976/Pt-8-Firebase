package com.example.firebasedemo;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.FirebaseApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements NoteAdapter.OnItemClickListener {
    private static final String TAG = "MainActivityNota";
    private static final String dbUrl = "https://fir-demo-c4788-default-rtdb.europe-west1.firebasedatabase.app";

    private EditText etTitulo;
    private EditText etContenido;
    private CheckBox chkImportante;
    private Button btnAdd;
    private RecyclerView rvNotes;
    private NoteAdapter adapter;

    private DatabaseReference notesRef;
    private final Map<String, Note> notesMap = new LinkedHashMap<>(); // keeps insertion order
    private ChildEventListener childListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // Initialize Firebase using google-services.json (if present)
        FirebaseApp.initializeApp(this);
        FirebaseAnalytics.getInstance(this);

        // Enable disk persistence for Realtime Database (optional)
        try {
            FirebaseDatabase.getInstance(dbUrl).setPersistenceEnabled(true);
        } catch (Exception e) {
            // setPersistenceEnabled can only be called once per process before any database usage;
            // if it's already enabled, ignore the exception.
            Log.d(TAG, "setPersistenceEnabled skipped: " + e.getMessage());
        }

        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etTitulo = findViewById(R.id.etTitulo);
        etContenido = findViewById(R.id.etContenido);
        chkImportante = findViewById(R.id.chkImportante);
        btnAdd = findViewById(R.id.btnAdd);
        rvNotes = findViewById(R.id.rvNotes);

        adapter = new NoteAdapter(this);
        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        rvNotes.setAdapter(adapter);

        notesRef = FirebaseDatabase.getInstance(dbUrl).getReference("notas");

        btnAdd.setOnClickListener(v -> addNoteFromInputs());

        attachDatabaseListener();
    }

    private void addNoteFromInputs() {
        String titulo = etTitulo.getText().toString().trim();
        String contenido = etContenido.getText().toString().trim();
        boolean importante = chkImportante.isChecked();

        if (titulo.isEmpty() && contenido.isEmpty()) {
            Toast.makeText(this, "El título o el contenido no pueden estar vacíos", Toast.LENGTH_SHORT).show();
            return;
        }

        Note note = new Note(titulo, contenido, importante);
        DatabaseReference newRef = notesRef.push();
        newRef.setValue(note)
                .addOnSuccessListener(aVoid -> {
                    // Clear inputs
                    etTitulo.setText("");
                    etContenido.setText("");
                    chkImportante.setChecked(false);
                    Toast.makeText(this, "Nota añadida", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error añadiendo nota", e);
                    Toast.makeText(this, "Error al añadir nota", Toast.LENGTH_SHORT).show();
                });
    }

    private void attachDatabaseListener() {
        if (childListener != null) return;

        childListener = new ChildEventListener() {
            @Override
            public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
                Note note = snapshot.getValue(Note.class);
                if (note == null) return;
                note.setId(snapshot.getKey());
                notesMap.put(note.getId(), note);
                refreshList();
            }

            @Override
            public void onChildChanged(DataSnapshot snapshot, String previousChildName) {
                Note note = snapshot.getValue(Note.class);
                if (note == null) return;
                note.setId(snapshot.getKey());
                notesMap.put(note.getId(), note);
                refreshList();
            }

            @Override
            public void onChildRemoved(DataSnapshot snapshot) {
                String key = snapshot.getKey();
                if (key != null) {
                    notesMap.remove(key);
                    refreshList();
                }
            }

            @Override
            public void onChildMoved(DataSnapshot snapshot, String previousChildName) {
                // Not needed
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Log.e(TAG, "Listener cancelled: " + error.getMessage());
            }
        };

        notesRef.addChildEventListener(childListener);
    }

    private void refreshList() {
        List<Note> list = new ArrayList<>(notesMap.values());
        adapter.setItems(list);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (childListener != null) {
            notesRef.removeEventListener(childListener);
            childListener = null;
        }
    }

    // When the user clicks an item in the list, show dialog to edit or delete
    @Override
    public void onItemClick(Note note) {
        showEditDialog(note);
    }

    private void showEditDialog(Note note) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar nota");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        final EditText etTitle = new EditText(this);
        etTitle.setHint("Títol");
        etTitle.setText(note.getTitulo());
        layout.addView(etTitle);

        final EditText etBody = new EditText(this);
        etBody.setHint("Contingut");
        etBody.setText(note.getContenido());
        layout.addView(etBody);

        final CheckBox cbImportant = new CheckBox(this);
        cbImportant.setText("Important");
        cbImportant.setChecked(Boolean.TRUE.equals(note.getImportante()));
        layout.addView(cbImportant);

        builder.setView(layout);

        builder.setPositiveButton("Guar dar", (dialog, which) -> {
            String newTitle = etTitle.getText().toString().trim();
            String newBody = etBody.getText().toString().trim();
            boolean newImportant = cbImportant.isChecked();

            Map<String, Object> updates = new LinkedHashMap<>();
            updates.put("titulo", newTitle);
            updates.put("contenido", newBody);
            updates.put("importante", newImportant);

            notesRef.child(note.getId()).updateChildren(updates)
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Nota actualitzada", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Error actualitzant", Toast.LENGTH_SHORT).show());
        });

        builder.setNeutralButton("Elim inar", (dialog, which) -> {
            notesRef.child(note.getId()).removeValue()
                    .addOnSuccessListener(aVoid -> Toast.makeText(this, "Nota eliminada", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(this, "Error eliminant", Toast.LENGTH_SHORT).show());
        });

        builder.setNegativeButton("Cancel·lar", null);
        builder.show();
    }
}