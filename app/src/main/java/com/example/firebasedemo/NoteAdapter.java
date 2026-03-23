package com.example.firebasedemo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {
    public interface OnItemClickListener {
        void onItemClick(Note note);
    }

    private final List<Note> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public NoteAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Note> notes) {
        items.clear();
        if (notes != null) items.addAll(notes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Note note = items.get(position);
        holder.bind(note, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvContenido;
        CheckBox chkImportante;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTitulo);
            tvContenido = itemView.findViewById(R.id.tvContenido);
            chkImportante = itemView.findViewById(R.id.chkImportante);
        }

        void bind(final Note note, final OnItemClickListener listener) {
            tvTitulo.setText(note.getTitulo());
            tvContenido.setText(note.getContenido());
            chkImportante.setChecked(Boolean.TRUE.equals(note.getImportante()));

            itemView.setOnClickListener(v -> listener.onItemClick(note));
        }
    }
}

