package com.example.dantas.adapter;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.database.AppDatabase;
import com.example.dantas.utils.CategoryUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.ViewHolder> {

    public interface OnBudgetDeleteListener {
        void onDelete(String categoryName);
    }

    private final Context context;
    private final OnBudgetDeleteListener deleteListener;
    private final List<String> categoryNames;
    private final Map<String, Integer> budgetValues = new HashMap<>();
    private final AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final boolean editMode;

    public BudgetAdapter(Context context, boolean editMode, List<String> categories, OnBudgetDeleteListener deleteListener) {
        this.context = context;
        this.editMode = editMode;
        this.categoryNames = new ArrayList<>(categories);
        this.deleteListener = deleteListener;
        this.db = AppDatabase.getInstance(context);
    }

    public void updateList(List<String> newList) {
        categoryNames.clear();
        categoryNames.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.set_budget_card_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String categoryName = categoryNames.get(position);

        holder.categoryName.setText(categoryName);
        Integer iconRes = CategoryUtils.CATEGORY_ICONS.get(categoryName);
        if (iconRes != null) holder.categoryIcon.setImageResource(iconRes);

        holder.deleteBtn.setVisibility(editMode ? View.VISIBLE : View.GONE);
        holder.deleteBtn.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(context)
                        .setTitle("Delete budget")
                        .setMessage("This can't be undone")
                        .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                        .setPositiveButton("Delete", (d, w) -> deleteListener.onDelete(categoryName))
                        .show()
        );

        // Remove stale watcher before rebinding
        if (holder.budgetInput.getTag() instanceof TextWatcher) {
            holder.budgetInput.removeTextChangedListener((TextWatcher) holder.budgetInput.getTag());
        }

        // Load from cache; fall back to DB if not cached
        Integer cached = budgetValues.get(categoryName);
        if (cached != null) {
            holder.budgetInput.setText(cached > 0 ? String.valueOf(cached) : "");
        } else {
            executor.execute(() -> {
                boolean exists = db.budgetDao().exists(categoryName) > 0;
                double budget = exists ? db.budgetDao().getAmountByCategory(categoryName) : 0.0;
                if (budget > 0) budgetValues.put(categoryName, (int) budget);
                holder.itemView.post(() -> {
                    if (categoryName.equals(holder.categoryName.getText().toString())) {
                        holder.budgetInput.setText(budget > 0 ? String.valueOf((int) budget) : "");
                    }
                });
            });
        }

        // Attach watcher to capture live input changes
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String val = s.toString().trim();
                if (val.isEmpty()) budgetValues.remove(categoryName);
                else budgetValues.put(categoryName, (int) Double.parseDouble(val));
            }
        };

        holder.budgetInput.addTextChangedListener(watcher);
        holder.budgetInput.setTag(watcher);
    }

    public Map<String, Integer> getBudgetValues() { return budgetValues; }

    @Override
    public int getItemCount() { return categoryNames.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView categoryIcon;
        TextView categoryName;
        TextInputEditText budgetInput;
        ImageButton deleteBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryIcon = itemView.findViewById(R.id.categoryIcon);
            categoryName = itemView.findViewById(R.id.categoryName);
            budgetInput = itemView.findViewById(R.id.budgetInput);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}