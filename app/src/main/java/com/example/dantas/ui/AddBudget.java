package com.example.dantas.ui;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.adapter.BudgetAdapter;
import com.example.dantas.database.AppDatabase;
import com.example.dantas.model.BudgetModel;
import com.example.dantas.viewmodel.BudgetViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddBudget extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_budget);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        boolean isEditMode = getIntent().getBooleanExtra("isEditMode", false);

        ImageButton backBtn = findViewById(R.id.backBtn);
        backBtn.setOnClickListener(v -> finish());

        MaterialButton cancelBtn = findViewById(R.id.cancelBtn);
        cancelBtn.setOnClickListener(v -> finish());

        BudgetViewModel viewModel = new ViewModelProvider(this).get(BudgetViewModel.class);

        BudgetAdapter adapter = new BudgetAdapter(this, isEditMode, new ArrayList<>(),
                categoryName -> viewModel.deleteBudget(categoryName));

        RecyclerView budgetRecycler = findViewById(R.id.budgetRecycler);
        budgetRecycler.setLayoutManager(new LinearLayoutManager(this));
        budgetRecycler.setAdapter(adapter);

        if (isEditMode) {
            viewModel.getBudgetedCategories().observe(this, adapter::updateList);
        } else {
            viewModel.getUnbudgetedCategories().observe(this, adapter::updateList);
        }

        MaterialButton saveBtn = findViewById(R.id.saveBtn);
        saveBtn.setOnClickListener(v -> saveBudgets(adapter, AppDatabase.getInstance(this)));
    }

    private void saveBudgets(BudgetAdapter adapter, AppDatabase db) {
        Map<String, Integer> budgetValues = adapter.getBudgetValues();

        if (budgetValues.isEmpty()) {
            Toast.makeText(this, "No budgets to save.", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            for (Map.Entry<String, Integer> entry : budgetValues.entrySet()) {
                if (entry.getValue() == null || entry.getValue() <= 0) continue;

                BudgetModel budget = new BudgetModel();
                budget.setCategoryName(entry.getKey());
                budget.setAmount(entry.getValue());
                db.budgetDao().insertOrUpdate(budget);
            }

            runOnUiThread(() -> {
                Toast.makeText(this, "Budget saved!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}