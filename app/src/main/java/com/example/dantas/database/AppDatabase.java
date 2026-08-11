package com.example.dantas.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.dantas.model.BudgetModel;
import com.example.dantas.model.TransactionModel;

@Database(entities = {TransactionModel.class, BudgetModel.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract TransactionDao transactionDao();
    public abstract  BudgetDao budgetDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "transaction_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
