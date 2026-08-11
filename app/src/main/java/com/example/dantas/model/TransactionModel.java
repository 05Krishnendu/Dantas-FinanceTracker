package com.example.dantas.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transaction_table")
public class TransactionModel {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private double amount;
    private String category;
    private String title;
    private String notes;
    private boolean isIncome;
    private long timestamp;

    public TransactionModel(double amount, String category, String title, String notes, boolean isIncome, long timestamp){
        this.amount = amount;
        this.category = category;
        this.title = title;
        this.notes = notes;
        this.isIncome = isIncome;
        this.timestamp = timestamp;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isIncome() {
        return isIncome;
    }

    public void setIncome(boolean income) {
        isIncome = income;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp() {
        timestamp = timestamp;
    }

}
