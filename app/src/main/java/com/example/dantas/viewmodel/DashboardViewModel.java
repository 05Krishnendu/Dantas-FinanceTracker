package com.example.dantas.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.dantas.model.TransactionModel;
import com.example.dantas.repository.OnTransactionResult;
import com.example.dantas.repository.TransactionRepository;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final TransactionRepository repository;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
    }

    public LiveData<List<TransactionModel>> getAllTransactions() {
        return repository.getAllTransactions();
    }

    public LiveData<List<TransactionModel>> getOnlyIncome() {
        return repository.getOnlyIncome();
    }

    public LiveData<List<TransactionModel>> getOnlyExpenses() {
        return repository.getOnlyExpenses();
    }

    public LiveData<List<TransactionModel>> getByMonth(long start, long end){
        return repository.getByMonth(start, end);
    }

    public void insert(TransactionModel transaction, OnTransactionResult callback) {
        repository.insert(transaction, callback);
    }

    public void update(TransactionModel transaction, OnTransactionResult callback) {
        repository.update(transaction, callback);
    }

    public void delete(TransactionModel transaction, OnTransactionResult callback){
        repository.delete(transaction, callback);
    }

    public LiveData<TransactionModel> getById(int id) {
        return repository.getById(id);
    }

    public LiveData<Double> getTotalIncome(){
        return repository.getTotalIncome();
    }

    public LiveData<Double> getTotalExpense(){
        return repository.getTotalExpense();
    }

}