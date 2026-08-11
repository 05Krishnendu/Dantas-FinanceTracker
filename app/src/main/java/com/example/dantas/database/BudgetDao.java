package com.example.dantas.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.dantas.model.BudgetModel;

import java.util.List;

@Dao
public interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(BudgetModel budgetModel);

    @Query("SELECT * FROM `budget_table` ORDER BY amount DESC")
    LiveData<List<BudgetModel>> getAllBudget();

    @Query("SELECT amount FROM `budget_table` WHERE categoryName = :categoryName")
    double getAmountByCategory(String categoryName);

    @Query("SELECT SUM(amount) FROM budget_table")
    LiveData<Double> getTotalBudget();

    @Query("SELECT COUNT(*) FROM budget_table WHERE categoryName = :categoryName")
    int exists(String categoryName);

    @Query("SELECT categoryName FROM budget_table")
    LiveData<List<String>> getBudgetedCategories();

    @Query("DELETE FROM budget_table WHERE categoryName = :categoryName")
    void deleteByCategory(String categoryName);
}
