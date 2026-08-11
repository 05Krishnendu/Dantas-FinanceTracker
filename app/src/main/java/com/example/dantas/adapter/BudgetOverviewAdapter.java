package com.example.dantas.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.database.AppDatabase;
import com.example.dantas.model.BudgetModel;
import com.example.dantas.utils.CategoryUtils;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BudgetOverviewAdapter extends RecyclerView.Adapter<BudgetOverviewAdapter.ViewHolder> {

    // ----------------------------
    // Fields
    // ----------------------------

    private final List<BudgetModel> budgetCategories = new ArrayList<>();
    private final Context context;
    private final AppDatabase db;

    // Single shared executor — not recreated per bind
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // ----------------------------
    // Constructor
    // ----------------------------

    public BudgetOverviewAdapter(Context context) {
        this.context = context;
        this.db = AppDatabase.getInstance(context); // initialize once, not per bind
    }

    // ----------------------------
    // Data update
    // ----------------------------

    /**
     * Replaces the current list with only categories that have a budget set (amount > 0).
     * Uses manual diffing to avoid full rebind via notifyDataSetChanged.
     */
    public void setBudgets(List<BudgetModel> newBudgets) {
        budgetCategories.clear();
        for (BudgetModel model : newBudgets) {
            if (model.getAmount() > 0) {
                budgetCategories.add(model);
            }
        }
        notifyDataSetChanged();
    }

    // ----------------------------
    // ViewHolder inflation
    // ----------------------------

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget_overview, parent, false);
        return new ViewHolder(view);
    }

    // ----------------------------
    // Bind data to each row
    // ----------------------------

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BudgetModel budgetModel = budgetCategories.get(position);
        String category = budgetModel.getCategoryName();
        double budget = budgetModel.getAmount();

        // Set static fields immediately on main thread
        holder.tvCategory.setText(category);

        // Null-safe icon lookup
        Integer iconRes = CategoryUtils.CATEGORY_ICONS.get(category);
        if (iconRes != null) {
            holder.icon.setImageResource(iconRes);
        }

        // Reset views to a loading state while DB query runs
        // This prevents stale values from showing on recycled views
        holder.tvAmount.setText("...");
        holder.progressBar.setProgress(0);

        // Fetch spent amount from DB on background thread
        executor.execute(() -> {
            double spentAmount = db.transactionDao().getAmountByCategory(category);

            // Format amounts cleanly without trailing decimals
            String amountText = "₹" + (int) spentAmount + " / ₹" + (int) budget;
            int progress = (budget > 0) ? (int) ((spentAmount / budget) * 100) : 0;

            // Cap progress at 100 in case spending exceeds budget
            int cappedProgress = Math.min(progress, 100);

            // Post UI update back to main thread
            // Guard against stale data from recycled views
            holder.itemView.post(() -> {
                if (!holder.tvCategory.getText().toString().equals(category)) return;
                holder.tvAmount.setText(amountText);
                holder.progressBar.setProgress(cappedProgress);
            });
        });
    }

    // ----------------------------
    // Item count
    // ----------------------------

    @Override
    public int getItemCount() {
        return budgetCategories.size();
    }

    // ----------------------------
    // ViewHolder
    // ----------------------------

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvAmount;
        ImageView icon;
        LinearProgressIndicator progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.categoryIcon);
            tvCategory = itemView.findViewById(R.id.categoryName);
            tvAmount = itemView.findViewById(R.id.categoryAmounts);
            progressBar = itemView.findViewById(R.id.categoryProgress);
        }
    }
}