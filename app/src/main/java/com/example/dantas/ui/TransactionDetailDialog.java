package com.example.dantas.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.dantas.R;
import com.example.dantas.model.TransactionModel;
import com.example.dantas.utils.CategoryUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import jp.wasabeef.blurry.Blurry;

public class TransactionDetailDialog extends DialogFragment {

    // ----------------------------
    // Constants
    // ----------------------------

    // Bundle keys — constants prevent typo bugs across newInstance and onViewCreated
    private static final String ARG_AMOUNT    = "amount";
    private static final String ARG_TITLE     = "title";
    private static final String ARG_CATEGORY  = "category";
    private static final String ARG_NOTES     = "notes";
    private static final String ARG_IS_INCOME = "isIncome";
    private static final String ARG_TIMESTAMP = "timestamp";
    private static final String ARG_ID = "id";

    // Date format created once — not per bind
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("dd MMM yyyy  hh:mm a", Locale.getDefault());

    // ----------------------------
    // Factory method
    // ----------------------------

    /**
     * Creates a new dialog instance with all transaction fields packed into a Bundle.
     * Using a Bundle (not passing the model directly) survives process death/recreation.
     */
    public static TransactionDetailDialog newInstance(TransactionModel transaction) {
        TransactionDetailDialog dialog = new TransactionDetailDialog();
        Bundle args = new Bundle();
        args.putDouble(ARG_AMOUNT,    transaction.getAmount());
        args.putString(ARG_TITLE,     transaction.getTitle());
        args.putString(ARG_CATEGORY,  transaction.getCategory());
        args.putString(ARG_NOTES,     transaction.getNotes());
        args.putBoolean(ARG_IS_INCOME, transaction.isIncome());
        args.putLong(ARG_TIMESTAMP,   transaction.getTimestamp());
        args.putInt(ARG_ID, transaction.getId());
        dialog.setArguments(args);
        return dialog;
    }

    // ----------------------------
    // Lifecycle
    // ----------------------------

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Transparent background so card shape and corners render properly
        setStyle(DialogFragment.STYLE_NO_FRAME, R.style.TransactionDetailDialogTheme);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_detail, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        if (window == null) return;

        window.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        window.setGravity(Gravity.CENTER);

        // Remove default dim — we use Blurry instead
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        // Apply blur to activity background
        View rootView = requireActivity().findViewById(android.R.id.content);
        Blurry.with(requireContext())
                .radius(10)
                .sampling(2)
                .animate(300)
                .onto((ViewGroup) rootView);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = getArguments();
        if (args == null) return;

        // Unpack bundle args
        double amount    = args.getDouble(ARG_AMOUNT);
        String title     = args.getString(ARG_TITLE);
        String category  = args.getString(ARG_CATEGORY);
        String notes     = args.getString(ARG_NOTES);
        boolean isIncome = args.getBoolean(ARG_IS_INCOME);
        int id = args.getInt(ARG_ID);
        long timestamp   = args.getLong(ARG_TIMESTAMP);

        // Bind views
        ImageButton btnClose    = view.findViewById(R.id.btnClose);
        ImageView detailIcon    = view.findViewById(R.id.detailIcon);
        TextView detailAmount   = view.findViewById(R.id.detailAmount);
        TextView detailType     = view.findViewById(R.id.detailType);
        TextView detailTitle    = view.findViewById(R.id.detailTitle);
        TextView detailCategory = view.findViewById(R.id.detailCategory);
        TextView detailDateTime = view.findViewById(R.id.detailDateTime);
        TextView detailNotes    = view.findViewById(R.id.detailNotes);
        FloatingActionButton editBtn = view.findViewById(R.id.editBtn);

        btnClose.setOnClickListener(v -> dismiss());

        // Amount
        detailAmount.setText("₹" + (int) amount);

        // Income / Expense badge
        detailType.setText(isIncome ? "Income" : "Expense");

        // Title — fallback to dash if empty
        detailTitle.setText(nullOrEmpty(title) ? "—" : title);

        // Category — fallback to dash if empty
        detailCategory.setText(nullOrEmpty(category) ? "—" : category);

        // Category icon — only set if category exists in the map
        if (!nullOrEmpty(category)) {
            Integer iconRes = CategoryUtils.CATEGORY_ICONS.get(category);
            if (iconRes != null) detailIcon.setImageResource(iconRes);
        }

        // Date & Time
        detailDateTime.setText(DATE_FORMAT.format(new Date(timestamp)));

        // Notes — fallback to dash if empty
        detailNotes.setText(nullOrEmpty(notes) ? "—" : notes);

        // Edit Button
        editBtn.setOnClickListener(v -> {
            //Removing Blur before leaving
            View rootView = requireActivity().findViewById(android.R.id.content);
            Blurry.delete((ViewGroup) rootView);

            Intent intent = new Intent(requireContext(), AddTransaction.class);
            intent.putExtra("transaction_id", id);
            startActivity(intent);
        });
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        // Remove blur when dialog closes
        View rootView = requireActivity().findViewById(android.R.id.content);
        Blurry.delete((ViewGroup) rootView);
    }

    // ----------------------------
    // Helpers
    // ----------------------------

    /** Returns true if the string is null or empty — used for fallback display logic */
    private boolean nullOrEmpty(@Nullable String value) {
        return value == null || value.isEmpty();
    }
}