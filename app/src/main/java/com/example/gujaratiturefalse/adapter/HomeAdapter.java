package com.example.gujaratiturefalse.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gujaratiturefalse.databinding.ItemCategoryBinding;
import com.example.gujaratiturefalse.model.HomeCategory;

import java.util.List;

public class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(HomeCategory category);
    }

    private final List<HomeCategory> categories;
    private final OnCategoryClickListener listener;

    public HomeAdapter(List<HomeCategory> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {
        holder.bind(categories.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemCategoryBinding binding;

        ViewHolder(@NonNull ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(HomeCategory category, OnCategoryClickListener listener) {
            binding.tvCategoryName.setText(category.getName());
            binding.imgIcon.setImageResource(category.getIconResId());

            itemView.setOnClickListener(v -> listener.onCategoryClick(category));
        }
    }
}
