package com.example.gujaratiturefalse.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gujaratiturefalse.R;
import com.example.gujaratiturefalse.databinding.ItemLeaderboardBinding;
import com.example.gujaratiturefalse.model.LeaderboardEntry;

import java.util.List;

public class LeaderboardAdapter
        extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    private final List<LeaderboardEntry> list;

    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(LeaderboardEntry entry);
    }

    public LeaderboardAdapter(List<LeaderboardEntry> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        ItemLeaderboardBinding binding = ItemLeaderboardBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {

        LeaderboardEntry entry = list.get(position);
        int rank = entry.getRank();

        // 1. Rank & Medal Logic
        if (rank == 1) {
            holder.binding.tvRank.setText("🥇");
            holder.binding.tvRank.setBackground(null);
            holder.binding.tvRank.setTextSize(24);
        } else if (rank == 2) {
            holder.binding.tvRank.setText("🥈");
            holder.binding.tvRank.setBackground(null);
            holder.binding.tvRank.setTextSize(24);
        } else if (rank == 3) {
            holder.binding.tvRank.setText("🥉");
            holder.binding.tvRank.setBackground(null);
            holder.binding.tvRank.setTextSize(24);
        } else {
            holder.binding.tvRank.setText(String.valueOf(rank));
            holder.binding.tvRank.setBackgroundResource(R.drawable.bg_circle_rank);
            holder.binding.tvRank.setTextSize(16);
        }

        holder.binding.tvName.setText(entry.getName());
        holder.binding.tvScore.setText(String.valueOf(entry.getScore()));

        // 2. Row Background Logic (User Highlight vs Default)
        if (entry.isCurrentUser()) {
            // Highlight for signed-in user (Green)
            holder.binding.rootLayout.setBackgroundColor(
                    androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), R.color.highlight_user));

            // Allow clicking to view details
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(entry);
                }
            });
        } else {
            // Default background for everyone else
            holder.binding.rootLayout.setBackgroundResource(R.drawable.bg_rank_default);
            holder.itemView.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemLeaderboardBinding binding;

        ViewHolder(ItemLeaderboardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
