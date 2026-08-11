package com.example.dantas.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.model.CategoryModel;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    // ----------------------------
    // Interface
    // ----------------------------

    /** Callback interface for when a category row is tapped */
    public interface OnCategorySelectedListener {
        void onCategorySelected(CategoryModel category);
    }

    // ----------------------------
    // Fields
    // ----------------------------

    private final List<CategoryModel> categories;
    private final OnCategorySelectedListener listener;

    // ----------------------------
    // Constructor
    // ----------------------------

    public CategoryAdapter(List<CategoryModel> categories, OnCategorySelectedListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    // ----------------------------
    // ViewHolder inflation
    // ----------------------------

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    // ----------------------------
    // Bind data to each row
    // ----------------------------

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryModel category = categories.get(position);

        holder.categoryIcon.setImageResource(category.getIcon());
        holder.categoryText.setText(category.getName());

        // Notify listener when a category is tapped
        // Null check ensures safe usage even if listener isn't set
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategorySelected(category);
            }
        });
    }

    // ----------------------------
    // Item count
    // ----------------------------

    @Override
    public int getItemCount() {
        return categories.size();
    }

    // ----------------------------
    // ViewHolder
    // ----------------------------

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView categoryIcon;
        TextView categoryText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryIcon = itemView.findViewById(R.id.categoryIcon);
            categoryText = itemView.findViewById(R.id.categoryText);
        }
    }
}