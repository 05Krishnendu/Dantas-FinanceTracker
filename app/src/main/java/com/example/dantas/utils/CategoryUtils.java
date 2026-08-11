package com.example.dantas.utils;

import com.example.dantas.R;

import java.util.HashMap;
import java.util.Map;

public class CategoryUtils {
    public static final Map<String, Integer> CATEGORY_ICONS = new HashMap<>();

    static {
        CATEGORY_ICONS.put("Food", R.drawable.ic_food);
        CATEGORY_ICONS.put("Transport", R.drawable.ic_transport);
        CATEGORY_ICONS.put("Shopping", R.drawable.ic_shopping);
        CATEGORY_ICONS.put("Bills", R.drawable.ic_bills);
        CATEGORY_ICONS.put("Health Care", R.drawable.ic_healthcare);
        CATEGORY_ICONS.put("Entertainment", R.drawable.ic_entertainment);
        CATEGORY_ICONS.put("Education", R.drawable.ic_education);
        CATEGORY_ICONS.put("Dining Out", R.drawable.ic_dining_out);
    }

}
