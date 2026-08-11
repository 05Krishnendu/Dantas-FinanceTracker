package com.example.dantas.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;


import androidx.lifecycle.LiveData;

import com.example.dantas.database.AppDatabase;
import com.example.dantas.database.TransactionDao;
import com.example.dantas.model.TransactionModel;

import java.util.List;
import java.util.concurrent.Executors;

public class TransactionRepository {
    private final TransactionDao dao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public TransactionRepository(Application application){
        AppDatabase db = AppDatabase.getInstance(application);
        dao = db.transactionDao();
    }

    public LiveData<List<TransactionModel>> getAllTransactions() {
        return dao.getAllTransactions();
    }

    public LiveData<List<TransactionModel>> getOnlyIncome() {
        return dao.getOnlyIncome();
    }

    public LiveData<List<TransactionModel>> getOnlyExpenses() {
        return dao.getOnlyExpenses();
    }

    public LiveData<List<TransactionModel>> getByMonth(long start, long end){
        return dao.getByMonth(start, end);
    }

    public LiveData<Double> getTotalIncome(){
        return dao.getTotalIncome();
    }

    public LiveData<Double> getTotalExpense(){
        return dao.getTotalExpense();
    }

    public void insert(TransactionModel transactions, OnTransactionResult callback){
        Executors.newSingleThreadExecutor().execute(() -> {
            try{
                dao.insert(transactions);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e){
                mainHandler.post(() -> callback.onError("Failed to save transaction"));
            }
        });
    }

    public void update(TransactionModel transaction, OnTransactionResult callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                dao.update(transaction);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e){
                mainHandler.post(() -> callback.onError("Failed to update transaction"));
            }
        });
    }

    public LiveData<TransactionModel> getById(int id) {
        return dao.getById(id);
    }

    public void delete(TransactionModel transaction, OnTransactionResult callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                dao.delete(transaction);
                mainHandler.post(callback::onSuccess);
            } catch (Exception e){
                mainHandler.post(() -> {callback.onError("failed to delete the transaction");});
            }
        });
    }
}
