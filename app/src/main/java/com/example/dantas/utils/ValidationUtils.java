package com.example.dantas.utils;

public class ValidationUtils {
    public static String validateAmount(String amount){
        if (amount == null || amount.trim().isEmpty()){
            return "Amount Required";
        }
        try {
            double amt = Double.parseDouble(amount.trim());
            if (amt <= 0){
                return "Amount must be greater than 0";
            } else if (amt > 10_000_000) {
                return "Amount seems too large";
            }
        }
        catch (NumberFormatException e){
            return "Enter a valid amount";
        }
        return null;
    }

    public static String validateTitle(String title){
        if (title == null || title.trim().isEmpty()) return "Title Required";
        else if (title.trim().length() > 50) return  "Title too long";
        else return null;
    }

    public static String validateNote(String note){
        if (note != null && note.trim().length() > 200){
            return "Note too long";
        } else return null;
    }

    public static String validateCategory(String selectedCategory) {
        if (selectedCategory == null) return "Category Required";
        else return null;
    }
}
