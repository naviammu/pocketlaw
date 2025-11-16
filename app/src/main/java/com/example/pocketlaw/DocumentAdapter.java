package com.example.pocketlaw;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.DocumentViewHolder> {
    private List<String> documents;
    private OnDocumentClickListener listener;

    public interface OnDocumentClickListener {
        void onDocumentClick(String documentId, int position);
    }

    public DocumentAdapter(List<String> documents, OnDocumentClickListener listener) {
        this.documents = documents;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DocumentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_document, parent, false);
        return new DocumentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DocumentViewHolder holder, int position) {
        String document = documents.get(position);
        holder.documentTitle.setText(document);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDocumentClick(document, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return documents.size();
    }

    public void updateDocuments(List<String> newDocuments) {
        this.documents = newDocuments;
        notifyDataSetChanged();
    }

    static class DocumentViewHolder extends RecyclerView.ViewHolder {
        TextView documentTitle;

        DocumentViewHolder(@NonNull View itemView) {
            super(itemView);
            documentTitle = itemView.findViewById(R.id.documentTitle);
        }
    }
} 