package com.example.pocketlaw;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LawTitleAdapter extends RecyclerView.Adapter<LawTitleAdapter.LawTitleViewHolder> {
    private List<String> lawTitles;
    private List<String> lawIds;
    private OnLawTitleClickListener listener;

    public interface OnLawTitleClickListener {
        void onLawTitleClick(String lawId, int position);
    }

    public LawTitleAdapter(List<String> lawTitles, List<String> lawIds, OnLawTitleClickListener listener) {
        this.lawTitles = lawTitles;
        this.lawIds = lawIds;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LawTitleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_law_title, parent, false);
        return new LawTitleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LawTitleViewHolder holder, int position) {
        String lawTitle = lawTitles.get(position);
        holder.lawTitle.setText(lawTitle);
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onLawTitleClick(lawIds.get(position), position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lawTitles.size();
    }

    public void updateLawTitles(List<String> newLawTitles, List<String> newLawIds) {
        this.lawTitles = newLawTitles;
        this.lawIds = newLawIds;
        notifyDataSetChanged();
    }

    static class LawTitleViewHolder extends RecyclerView.ViewHolder {
        TextView lawTitle;

        LawTitleViewHolder(@NonNull View itemView) {
            super(itemView);
            lawTitle = itemView.findViewById(R.id.lawTitle);
        }
    }
} 