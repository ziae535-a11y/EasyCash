package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.myapplication.databinding.FragmentThridBinding;

import java.util.ArrayList;
import java.util.List;

public class ThirdFragment extends Fragment {

    private FragmentThridBinding binding;
    private TransactionAdapter adapter;
    private final List<Transaction> transactionList = new ArrayList<>();

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentThridBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnBackT.setOnClickListener(v-> NavHostFragment.findNavController(ThirdFragment.this).navigateUp());

        // Setup RecyclerView with actual Transaction model
        adapter = new TransactionAdapter(transactionList);

        // Adapter par click listener set karein taake receipt open ho sake
        adapter.setOnItemClickListener(transaction -> {
            Bundle receiptBundle = new Bundle();
            receiptBundle.putString("tid", transaction.getTid());
            receiptBundle.putString("receiver_phone", transaction.getReceiverInfo());
            receiptBundle.putDouble("amount", transaction.getAmount());

            if (transaction.getTimestamp() != null) {
                receiptBundle.putLong("timestamp", transaction.getTimestamp().getTime());
            }

            try {
                NavHostFragment.findNavController(ThirdFragment.this)
                        .navigate(R.id.transactionReceiptFragment, receiptBundle);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        if (binding.rvTransactions != null) {
            binding.rvTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.rvTransactions.setAdapter(adapter);
        }

        // Load Transaction History
        loadTransactionHistory();
    }

    private void loadTransactionHistory() {
        if (UserSession.currentPhone == null || UserSession.currentPhone.isEmpty()) return;

        // Yahan aap apne backend se transactions fetch karne ke liye Retrofit call laga sakte hain
        // Masalan: RetrofitClient.getApiService().getTransactions(UserSession.currentPhone)...
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}