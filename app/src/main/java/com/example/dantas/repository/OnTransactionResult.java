package com.example.dantas.repository;

public interface OnTransactionResult {
    void onSuccess();
    void onError(String message);
}