package com.example.expensetracker.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.interfaces.OnTransactionActionListener;
import com.example.expensetracker.models.Transaction;

import java.util.ArrayList;

/**
 * Shows a list of Transaction objects in a RecyclerView.
 * POLYMORPHISM: onBindViewHolder calls getTitle(), getDisplayAmount(), getColorRes()...
 * on a Transaction reference - the Income / Expense class decides what is returned.
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private final Context context;
    private final OnTransactionActionListener listener;
    private final boolean showDelete;
    private ArrayList<Transaction> transactions;

    /** Constructor overload 1: delete button is visible. */
    public TransactionAdapter(Context context, ArrayList<Transaction> transactions,
                              OnTransactionActionListener listener) {
        this(context, transactions, listener, true);
    }

    /** Constructor overload 2: choose whether the delete button is visible. */
    public TransactionAdapter(Context context, ArrayList<Transaction> transactions,
                              OnTransactionActionListener listener, boolean showDelete) {
        this.context = context;
        this.transactions = transactions;
        this.listener = listener;
        this.showDelete = showDelete;
    }

    public void setTransactions(ArrayList<Transaction> newList) {
        this.transactions = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        final Transaction t = transactions.get(position);
        int color = ContextCompat.getColor(context, t.getColorRes());

        holder.tvTitle.setText(t.getTitle());
        holder.tvSubtitle.setText(t.getSubtitle());
        holder.tvAmount.setText(t.getDisplayAmount());
        holder.tvAmount.setTextColor(color);
        holder.ivIcon.setImageResource(t.getIconRes());
        holder.ivIcon.setColorFilter(color);
        holder.btnDelete.setVisibility(showDelete ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClicked(t);
            }
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClicked(t);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvAmount;
        final ImageButton btnDelete;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_icon);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvSubtitle = itemView.findViewById(R.id.tv_subtitle);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
