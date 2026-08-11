package com.example.dantas.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.dantas.database.AppDatabase;
import com.example.dantas.utils.CategoryUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class BudgetViewModel extends AndroidViewModel {

    private final AppDatabase db;
    private final LiveData<List<String>> budgetedCategories;

    public BudgetViewModel(@NonNull Application application) {
        super(application);
        db = AppDatabase.getInstance(application);
        budgetedCategories = db.budgetDao().getBudgetedCategories();
    }

    // Categories that already have a budget
    public LiveData<List<String>> getBudgetedCategories() {
        return budgetedCategories;
    }

    // Categories that don't have a budget yet
    public LiveData<List<String>> getUnbudgetedCategories() {
        return Transformations.map(budgetedCategories, budgeted -> {
            List<String> all = new ArrayList<>(CategoryUtils.CATEGORY_ICONS.keySet());
            all.removeAll(budgeted);
            return all;
        });
    }

    public void deleteBudget(String categoryName) {
        Executors.newSingleThreadExecutor().execute(() ->
                db.budgetDao().deleteByCategory(categoryName)
        );
    }
}