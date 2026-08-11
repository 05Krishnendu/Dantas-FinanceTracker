package com.example.dantas.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.adapter.CategoryAdapter;
import com.example.dantas.model.CategoryModel;
import com.example.dantas.model.TransactionModel;
import com.example.dantas.repository.OnTransactionResult;
import com.example.dantas.utils.CategoryUtils;
import com.example.dantas.utils.ValidationUtils;
import com.example.dantas.viewmodel.DashboardViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AddTransaction extends AppCompatActivity {

    // ----------------------------
    // Fields
    // ----------------------------

    private DashboardViewModel viewModel;
    private TransactionModel existingTransaction = null;
    private String selectedCategory = "";

    // Views stored as fields to avoid repeated findViewById calls
    private EditText amountEt, titleEt, notesEt;
    private ImageView categoryIcon;
    private TextView categoryText;
    private LinearLayout categoryPicker;
    private MaterialButtonToggleGroup toggleGroup;
    private MaterialButton deleteBtn;

    // ----------------------------
    // Lifecycle
    // ----------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_transaction);

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        initViews();
        setupToggleGroup();
        setupCategoryPicker();
        handleEditMode();
        setupSaveButton();
    }

    // ----------------------------
    // View initialization
    // ----------------------------

    private void initViews() {
        amountEt      = findViewById(R.id.amount);
        titleEt       = findViewById(R.id.title);
        notesEt       = findViewById(R.id.notes);
        categoryIcon  = findViewById(R.id.categoryIcon);
        categoryText  = findViewById(R.id.categoryText);
        categoryPicker = findViewById(R.id.categoryPicker);
        toggleGroup   = findViewById(R.id.toggleGroup);
        deleteBtn = findViewById(R.id.deleteBtn);

        // Category picker hidden by default — only shown for Expense
        categoryPicker.setVisibility(View.GONE);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
        ((MaterialButton) findViewById(R.id.cancelBtn)).setOnClickListener(v -> finish());
    }

    // ----------------------------
    // Toggle group
    // ----------------------------

    private void setupToggleGroup() {
        // Show/hide category picker and update checkmark icon based on selection
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            MaterialButton selectedBtn = findViewById(checkedId);
            if (isChecked) {
                categoryPicker.setVisibility(
                        checkedId == R.id.btn_Expense ? View.VISIBLE : View.GONE);
                selectedBtn.setIconResource(R.drawable.ic_check);
                selectedBtn.setIconGravity(MaterialButton.ICON_GRAVITY_TEXT_START);
                selectedBtn.setIconPadding(8);
            } else {
                selectedBtn.setIcon(null);
            }
        });
    }

    // ----------------------------
    // Category picker bottom sheet
    // ----------------------------

    private void setupCategoryPicker() {
        // Build category list once from CategoryUtils map
        List<CategoryModel> categoryList = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : CategoryUtils.CATEGORY_ICONS.entrySet()) {
            categoryList.add(new CategoryModel(entry.getKey(), entry.getValue()));
        }

        categoryPicker.setOnClickListener(v -> {
            BottomSheetDialog sheet = new BottomSheetDialog(this);
            View sheetView = LayoutInflater.from(this)
                    .inflate(R.layout.bottom_sheet_category, null);

            RecyclerView rv = sheetView.findViewById(R.id.categoryRecyclerView);
            rv.setLayoutManager(new GridLayoutManager(this, 3));
            rv.setAdapter(new CategoryAdapter(categoryList, selected -> {
                // Update selected category and reflect in UI
                selectedCategory = selected.getName();
                categoryIcon.setImageResource(selected.getIcon());
                categoryText.setText(selected.getName());
                sheet.dismiss();
            }));

            sheet.setContentView(sheetView);
            sheet.show();
        });
    }

    // ----------------------------
    // Edit mode — prefill from intent
    // ----------------------------

    private void handleEditMode() {
        int editId = getIntent().getIntExtra("transaction_id", -1);
        if (editId == -1) return;

        deleteBtn.setVisibility(View.VISIBLE);
        deleteBtn.setOnClickListener(v -> {
            if (existingTransaction == null) return;
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Delete transaction")
                    .setMessage("This can't be undone")
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Delete", (dialog, which) -> {
                        viewModel.delete(existingTransaction, new OnTransactionResult() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(AddTransaction.this, "Transaction deleted", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                            @Override
                            public void onError(String message) {
                                Toast.makeText(AddTransaction.this, message, Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .show();
        });

        viewModel.getById(editId).observe(this, transaction -> {
            if (transaction == null) return;

            existingTransaction = transaction;

            amountEt.setText(String.valueOf((int) transaction.getAmount()));
            titleEt.setText(transaction.getTitle());
            notesEt.setText(transaction.getNotes());
            selectedCategory = transaction.getCategory();
            categoryText.setText(transaction.getCategory());
            toggleGroup.check(transaction.isIncome()
                    ? R.id.btn_Income
                    : R.id.btn_Expense);
        });
    }

    // ----------------------------
    // Save
    // ----------------------------

    private void setupSaveButton() {
        MaterialButton saveBtn = findViewById(R.id.saveBtn);
        saveBtn.setOnClickListener(v -> {
            // Validate amount
            String amountStr = amountEt.getText().toString().trim();
            String errAmt = ValidationUtils.validateAmount(amountStr);
            if (errAmt != null) {
                amountEt.setError(errAmt);
                amountEt.requestFocus();
                return;
            }

            // Validate title
            String title = titleEt.getText().toString().trim();
            String errTitle = ValidationUtils.validateTitle(title);
            if (errTitle != null) {
                titleEt.setError(errTitle);
                titleEt.requestFocus();
                return;
            }

            // Validate Notes
            String notes = notesEt.getText().toString().trim();
            String errNotes = ValidationUtils.validateNote(notes);
            if (errNotes != null){
                notesEt.setError(errNotes);
                notesEt.requestFocus();
                return;
            }

            boolean isIncome = toggleGroup.getCheckedButtonId() == R.id.btn_Income;

            // Validate category for expense
            if (!isIncome) {
                String errCategory = ValidationUtils.validateCategory(selectedCategory);
                if (errCategory != null) {
                    Toast.makeText(this, errCategory, Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            if (existingTransaction != null) {
                // UPDATE — modify existing transaction fields and persist
                existingTransaction.setAmount(Double.parseDouble(amountStr));
                existingTransaction.setTitle(title);
                existingTransaction.setNotes(notesEt.getText().toString().trim());
                existingTransaction.setCategory(selectedCategory);
                existingTransaction.setIncome(isIncome);
                viewModel.update(existingTransaction, new OnTransactionResult() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(AddTransaction.this, "Transaction saved", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(AddTransaction.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                // INSERT — create a new transaction with current timestamp
                viewModel.insert(new TransactionModel(
                        Double.parseDouble(amountStr),
                        selectedCategory,
                        title,
                        notesEt.getText().toString().trim(),
                        isIncome,
                        System.currentTimeMillis()
                ), new OnTransactionResult() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(AddTransaction.this, "Transaction saved", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(AddTransaction.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
}