package com.example.dantas.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.dantas.model.TransactionModel;

import java.util.List;

@Dao
public interface TransactionDao {
    @Insert
    void insert(TransactionModel transaction);

    @Query("Select * FROM transaction_table")
    LiveData<List<TransactionModel>> getAllTransactions();

    @Update
    void update(TransactionModel transaction);

    @Query("SELECT * FROM transaction_table WHERE id=:id LIMIT 1")
    LiveData<TransactionModel> getById(int id);

    @Query("SELECT * FROM transaction_table WHERE isIncome=1")
    LiveData<List<TransactionModel>> getOnlyIncome();

    @Query("SELECT * FROM transaction_table WHERE isIncome=0")
    LiveData<List<TransactionModel>> getOnlyExpenses();

    @Query("SELECT * FROM transaction_table WHERE timestamp >= :start AND timestamp <= :end ORDER BY timestamp DESC")
    LiveData<List<TransactionModel>> getByMonth(long start, long end);

    @Query("SELECT SUM(amount) FROM transaction_table WHERE isIncome=1")
    LiveData<Double> getTotalIncome();

    @Query("SELECT SUM(amount) FROM transaction_table WHERE isIncome=0")
    LiveData<Double> getTotalExpense();

    @Query("SELECT amount FROM transaction_table WHERE category = :categoryName")
    double getAmountByCategory(String categoryName);

    @Delete
    void delete(TransactionModel transaction);
}
