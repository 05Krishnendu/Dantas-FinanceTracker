package com.example.dantas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.adapter.BudgetOverviewAdapter;
import com.example.dantas.database.AppDatabase;
import com.example.dantas.utils.CategoryUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BudgetOverview extends AppCompatActivity {

    // ----------------------------
    // Fields
    // ----------------------------

    private TextView tvTotalBudget, tvTotalSpent, tvRemaining;

    // Single shared executor — shut down in onDestroy to prevent thread leaks
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // ----------------------------
    // Lifecycle
    // ----------------------------

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.budget_overview_layout);

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        AppDatabase db = AppDatabase.getInstance(this);

        initViews();
        setupSummaryObservers(db);
        setupRecyclerView(db);
        setupButtons(db);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Shut down executor to avoid thread leaks if activity is destroyed mid-query
        executor.shutdown();
    }

    // ----------------------------
    // View initialization
    // ----------------------------

    private void initViews() {
        tvTotalBudget = findViewById(R.id.tvTotalBudget);
        tvTotalSpent  = findViewById(R.id.tvTotalSpent);
        tvRemaining   = findViewById(R.id.tvRemaining);
    }

    // ----------------------------
    // Summary card observers
    // ----------------------------

    private void setupSummaryObservers(AppDatabase db) {
        // Total budget — observed via LiveData (auto-updates on DB change)
        db.budgetDao().getTotalBudget().observe(this, totalBudget -> {
            if (totalBudget != null) {
                tvTotalBudget.setText("₹" + totalBudget.intValue());
            }
        });

        // Spent and remaining — computed on background thread from per-category data
        executor.execute(() -> {
            List<String> budgetedCategories = new ArrayList<>();
            double totalBudgetAmount = 0;

            // Collect categories that have a budget set
            for (String category : CategoryUtils.CATEGORY_ICONS.keySet()) {
                double amount = db.budgetDao().getAmountByCategory(category);
                if (amount > 0) {
                    totalBudgetAmount += amount;
                    budgetedCategories.add(category);
                }
            }

            // Sum spent amounts across all budgeted categories
            double totalSpent = 0;
            for (String category : budgetedCategories) {
                totalSpent += db.transactionDao().getAmountByCategory(category);
            }

            // Remaining cannot go below 0
            double totalRemaining = Math.max(totalBudgetAmount - totalSpent, 0);

            // Capture finals for lambda
            final double finalSpent = totalSpent;
            final double finalRemaining = totalRemaining;

            runOnUiThread(() -> {
                tvTotalSpent.setText("₹" + (int) finalSpent);
                tvRemaining.setText("₹" + (int) finalRemaining);
            });
        });
    }

    // ----------------------------
    // RecyclerView
    // ----------------------------

    private void setupRecyclerView(AppDatabase db) {
        BudgetOverviewAdapter adapter = new BudgetOverviewAdapter(this);
        RecyclerView recyclerView = findViewById(R.id.budgetDetailRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Observe all budgets — adapter filters out zero-amount entries internally
        db.budgetDao().getAllBudget().observe(this, adapter::setBudgets);
    }

    // ----------------------------
    // Buttons
    // ----------------------------

    private void setupButtons(AppDatabase db) {
        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        MaterialButton editBtn = findViewById(R.id.editBudgetBtn);
        editBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddBudget.class);
            intent.putExtra("isEditMode", true);
            startActivity(intent);
        });

        FloatingActionButton addBtn = findViewById(R.id.addBtn);
        addBtn.setOnClickListener(v -> startActivity(new Intent(this, AddBudget.class)));
    }
}