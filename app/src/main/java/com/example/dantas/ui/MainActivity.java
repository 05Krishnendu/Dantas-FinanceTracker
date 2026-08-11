package com.example.dantas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.adapter.TransactionAdapter;
import com.example.dantas.database.AppDatabase;
import com.example.dantas.viewmodel.DashboardViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    // ----------------------------
    // Fields
    // ----------------------------

    private DashboardViewModel viewModel;
    private TransactionAdapter adapter;

    // Current month being viewed in the navigator
    private int currentMonth, currentYear;
    // Today's month/year — used to block navigating into the future
    private int presentMonth, presentYear;

    // Cached summary values — updated by LiveData observers
    private double varIncome, varExpense, varTotalBudget;

    // Budget card views — toggled between empty/filled states
    private LinearLayout emptyBudgetCard, filledBudgetState;
    private CircularProgressIndicator budgetProgressIndicator;
    private TextView budgetProgressText;

    // Balance card views — stored as fields to avoid repeated findViewById
    private TextView tvTotalIncome, tvTotalExpense, tvBalance;

    RecyclerView recyclerView;
    ConstraintLayout emptyRecyclerView;

    // Month names used in navigator display
    private static final String[] MONTH_NAMES = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    // ----------------------------
    // Lifecycle
    // ----------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        initViews();
        setupToolbar();
        setupBalanceCard();
        setupBudgetCard();
        setupMonthNavigator();
        setupFilterButton();
        setupRecyclerView();
        setupFab();
    }

    // ----------------------------
    // View initialization
    // ----------------------------

    private void initViews() {
        tvTotalIncome  = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvBalance      = findViewById(R.id.balance);

        emptyBudgetCard          = findViewById(R.id.emptyBudgetState);
        filledBudgetState        = findViewById(R.id.filledBudgetState);
        budgetProgressIndicator  = findViewById(R.id.budgetProgressIndicator);
        budgetProgressText       = findViewById(R.id.budgetProgressText);
    }

    // ----------------------------
    // Toolbar
    // ----------------------------

    private void setupToolbar() {
        MaterialToolbar toolBar = findViewById(R.id.toolBar);
        setSupportActionBar(toolBar);
    }

    // ----------------------------
    // Balance card
    // ----------------------------

    private void setupBalanceCard() {
        // Both income and expense observers trigger a full card refresh
        viewModel.getTotalIncome().observe(this, income -> {
            varIncome = income != null ? income : 0.0;
            updateBalanceCard();
        });

        viewModel.getTotalExpense().observe(this, expense -> {
            varExpense = expense != null ? expense : 0.0;
            updateBalanceCard();
            updateBudgetCard(); // expense affects budget progress too
        });
    }

    // ----------------------------
    // Budget card
    // ----------------------------

    private void setupBudgetCard() {
        // Tap — navigate to AddBudget if none set, BudgetOverview otherwise
        MaterialCardView budgetCard = findViewById(R.id.budgetCard);
        budgetCard.setOnClickListener(v -> startActivity(new Intent(this,
                varTotalBudget == 0 ? AddBudget.class : BudgetOverview.class)));

        // Observe total budget from DB
        AppDatabase db = AppDatabase.getInstance(this);
        db.budgetDao().getTotalBudget().observe(this, totalBudget -> {
            varTotalBudget = totalBudget != null ? totalBudget : 0.0;
            updateBudgetCard();
        });
    }

    // ----------------------------
    // Month navigator
    // ----------------------------

    private void setupMonthNavigator() {
        Calendar calendar = Calendar.getInstance();
        presentMonth = calendar.get(Calendar.MONTH);
        presentYear  = calendar.get(Calendar.YEAR);
        currentMonth = presentMonth;
        currentYear  = presentYear;

        updateMonthYearDisplay();

        // Previous month — no lower bound
        ImageButton prevBtn = findViewById(R.id.btnPrevious);
        prevBtn.setOnClickListener(v -> {
            currentMonth--;
            if (currentMonth < 0) {
                currentMonth = 11;
                currentYear--;
            }
            updateMonthYearDisplay();
            loadTransactionsByMonth();
        });

        // Next month — blocked at current real month to prevent future navigation
        ImageButton nextBtn = findViewById(R.id.btnNext);
        nextBtn.setOnClickListener(v -> {
            boolean isFuture = (currentYear * 100 + currentMonth)
                    >= (presentYear * 100 + presentMonth);
            if (isFuture) return;

            currentMonth++;
            if (currentMonth > 11) {
                currentMonth = 0;
                currentYear++;
            }
            updateMonthYearDisplay();
            loadTransactionsByMonth();
        });
    }

    // ----------------------------
    // Filter button
    // ----------------------------

    private void setupFilterButton() {
        MaterialButton filterBtn = findViewById(R.id.spinnerType);
        filterBtn.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, filterBtn);
            popup.getMenu().add(0, 0, 0, "All");
            popup.getMenu().add(0, 1, 1, "Income");
            popup.getMenu().add(0, 2, 2, "Expenses");

            popup.setOnMenuItemClickListener(item -> {
                String selected = item.getTitle().toString();
                filterBtn.setText(selected);

                // Swap LiveData source based on filter selection
                switch (selected) {
                    case "Income":
                        viewModel.getOnlyIncome().observe(this,
                                transactions -> adapter.updateData(transactions));
                        break;
                    case "Expenses":
                        viewModel.getOnlyExpenses().observe(this,
                                transactions -> adapter.updateData(transactions));
                        break;
                    default:
                        viewModel.getAllTransactions().observe(this,
                                transactions -> adapter.updateData(transactions));
                        break;
                }
                return true;
            });
            popup.show();
        });
    }

    // ----------------------------
    // RecyclerView
    // ----------------------------

    private void setupRecyclerView() {
        recyclerView = findViewById(R.id.recyclerViewContainer);
        emptyRecyclerView = findViewById(R.id.emptyRecyclerView);

        // Reverse layout so newest transactions appear at the bottom
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setReverseLayout(true);
        layoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(layoutManager);

        adapter = new TransactionAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        // Default: load all transactions for current month on launch
        viewModel.getAllTransactions().observe(this, transactions -> {
            if (transactions == null){
                recyclerView.setVisibility(View.GONE);
                emptyRecyclerView.setVisibility(View.VISIBLE);
            } else {
                adapter.updateData(transactions);
                recyclerView.setVisibility(View.VISIBLE);
                emptyRecyclerView.setVisibility(View.GONE);
            }
        });
    }

    // ----------------------------
    // FAB
    // ----------------------------

    private void setupFab() {
        FloatingActionButton fab = findViewById(R.id.add_transaction_btn);
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddTransaction.class)));
    }

    // ----------------------------
    // UI update helpers
    // ----------------------------

    /** Refreshes balance, income, and expense TextViews */
    private void updateBalanceCard() {
        tvTotalIncome.setText("₹" + (int) varIncome);
        tvTotalExpense.setText("₹" + (int) varExpense);

        double balance = varIncome - varExpense;
        // Show negative balance with explicit minus sign
        tvBalance.setText(balance >= 0
                ? "₹" + (int) balance
                : "- ₹" + (int) Math.abs(balance));
    }

    /** Toggles between empty/filled budget card and updates progress indicator */
    private void updateBudgetCard() {
        if (varTotalBudget == 0) {
            emptyBudgetCard.setVisibility(View.VISIBLE);
            filledBudgetState.setVisibility(View.GONE);
            return;
        }

        emptyBudgetCard.setVisibility(View.GONE);
        filledBudgetState.setVisibility(View.VISIBLE);

        // Cap at 100 so progress bar doesn't overflow when over budget
        int percent = Math.min((int) ((varExpense / varTotalBudget) * 100), 100);

        // Color shifts from primary → warning → red as budget is consumed
        int indicatorColor;
        if (percent >= 90) {
            indicatorColor = ContextCompat.getColor(this, R.color.expense_red);
        } else if (percent >= 75) {
            indicatorColor = ContextCompat.getColor(this, R.color.warning_orange);
        } else {
            indicatorColor = ContextCompat.getColor(this, R.color.primary);
        }

        budgetProgressIndicator.setIndicatorColor(indicatorColor);
        budgetProgressIndicator.setProgress(percent);

        TextView budgetPercentText = findViewById(R.id.budgetPercentText);
        budgetPercentText.setText(percent + "%");
        budgetProgressText.setText("₹" + (int) varExpense + " / ₹" + (int) varTotalBudget);
    }

    /** Loads transactions filtered to the currently displayed month */
    private void loadTransactionsByMonth() {
        long[] range = getMonthRange();
        viewModel.getByMonth(range[0], range[1]).observe(this, transactions -> {
            if (transactions == null || transactions.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyRecyclerView.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyRecyclerView.setVisibility(View.GONE);
                adapter.updateData(transactions);
            }
        });
    }

    /** Updates the month/year TextView in the navigator bar */
    private void updateMonthYearDisplay() {
        TextView monthYear = findViewById(R.id.filterByMonthYear);
        String shortYear = "'" + String.valueOf(currentYear).substring(2);
        monthYear.setText(MONTH_NAMES[currentMonth] + " " + shortYear);
    }

    /** Returns [startMillis, endMillis] for the currently selected month */
    private long[] getMonthRange() {
        Calendar start = Calendar.getInstance();
        start.set(currentYear, currentMonth, 1, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.set(currentYear, currentMonth,
                start.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
        end.set(Calendar.MILLISECOND, 999);

        return new long[]{start.getTimeInMillis(), end.getTimeInMillis()};
    }
}