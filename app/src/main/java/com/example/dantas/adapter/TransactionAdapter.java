package com.example.dantas.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dantas.R;
import com.example.dantas.model.TransactionModel;
import com.example.dantas.ui.AddTransaction;
import com.example.dantas.ui.TransactionDetailDialog;
import com.example.dantas.utils.CategoryUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    // ----------------------------
    // Fields
    // ----------------------------

    private final List<TransactionModel> transactionList;
    private final Context context;

    // Date formatters created once — not per bind — to avoid repeated object allocation
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    // ----------------------------
    // Constructor
    // ----------------------------

    public TransactionAdapter(List<TransactionModel> transactionList, Context context) {
        this.transactionList = transactionList;
        this.context = context;
    }

    // ----------------------------
    // Data update
    // ----------------------------

    /** Replaces the current list and refreshes the RecyclerView */
    public void updateData(List<TransactionModel> newList) {
        transactionList.clear();
        transactionList.addAll(newList);
        notifyDataSetChanged();
    }

    // ----------------------------
    // ViewHolder inflation
    // ----------------------------

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    // ----------------------------
    // Bind data to each row
    // ----------------------------

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransactionModel transaction = transactionList.get(position);

        // Tap — open transaction detail dialog
        holder.itemView.setOnClickListener(v -> {
            TransactionDetailDialog dialog = TransactionDetailDialog.newInstance(transaction);
            dialog.show(((AppCompatActivity) context).getSupportFragmentManager(), "detail");
        });

        // Long press — open edit screen with transaction pre-filled
        holder.itemView.setOnLongClickListener(v -> {
            Intent intent = new Intent(context, AddTransaction.class);
            intent.putExtra("transaction_id", transaction.getId());
            context.startActivity(intent);
            return true;
        });

        // Category icon — fallback to cash icon if category not found
        int iconRes = CategoryUtils.CATEGORY_ICONS.getOrDefault(
                transaction.getCategory(), R.drawable.ic_cash);
        holder.tvIcon.setImageResource(iconRes);

        // Title
        holder.tvName.setText(transaction.getTitle());

        // Format timestamp into separate date and time strings
        Date date = new Date(transaction.getTimestamp());
        holder.tvDate.setText(dateFormat.format(date));
        holder.tvTime.setText(timeFormat.format(date));

        // Amount — green for income, red for expense
        // Using color resources instead of hardcoded hex for theme consistency
        if (transaction.isIncome()) {
            holder.tvAmount.setText("+ ₹" + (int) transaction.getAmount());
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.income_green));
        } else {
            holder.tvAmount.setText("- ₹" + (int) transaction.getAmount());
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.expense_red));
        }
    }

    // ----------------------------
    // Item count
    // ----------------------------

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    // ----------------------------
    // ViewHolder
    // ----------------------------

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvTime, tvDate;
        ImageView tvIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvIcon = itemView.findViewById(R.id.iconTransaction);
        }
    }
}