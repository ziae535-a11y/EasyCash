package com.example.myapplication;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private List<Transaction> transactionList;

    public TransactionAdapter(List<Transaction> transactionList) {
        this.transactionList = transactionList;
    }
    public interface OnItemClickListener {
        void onItemClick(Transaction transaction);
    }
    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);
        String currentPhone = UserSession.currentPhone != null ? UserSession.currentPhone.trim() : "";

        String sender = transaction.getSenderPhone() != null ? transaction.getSenderPhone() : "";
        String receiver = transaction.getReceiverInfo() != null ? transaction.getReceiverInfo() : "";

        // Check if logged-in user is receiver
        boolean isReceived = receiver.contains(currentPhone);

        if (isReceived) {
            // RECEIVED MONEY (+ GREEN)
            holder.tvTitle.setText("Received from: " + sender);
            holder.tvAmount.setText(String.format("+ Rs. %,.2f", transaction.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#00FF66")); // Bright Green for Blue Card
        } else {
            // SENT MONEY (- RED)
            holder.tvTitle.setText("Sent to: " + receiver);
            holder.tvAmount.setText(String.format("- Rs. %,.2f", transaction.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#FF4D4D")); // Bright Red for Blue Card
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(transaction);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactionList != null ? transactionList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTxTitle);
            tvAmount = itemView.findViewById(R.id.tvTxAmount);
        }
    }

}
