package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentTransactionReceiptBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TransactionReceiptFragment extends Fragment {

    private FragmentTransactionReceiptBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentTransactionReceiptBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Unpack passed bundle values
        if (getArguments() != null) {
            String tid = getArguments().getString("tid", "00000000000000");
            String receiverName = getArguments().getString("receiver_name", "EasyCash User");
            String receiverPhone = getArguments().getString("receiver_phone", "N/A");
            double amount = getArguments().getDouble("amount", 0.0);

            binding.tvReceiptTID.setText(tid);
            binding.tvReceiptReceiverName.setText(receiverName);
            binding.tvReceiptReceiverPhone.setText(receiverPhone);
            binding.tvReceiptAmount.setText(String.format("Rs. %,.2f", amount));
        }

        // 2. Format & display Date & Time (Bundle se asli timestamp uthayega)
        long timestampMillis = getArguments() != null ? getArguments().getLong("timestamp", 0L) : 0L;

        // Agar bundle mein timestamp mila toh woh use karega, warna fallback ke tor par current date dikhayega
        Date transactionDate = (timestampMillis > 0) ? new Date(timestampMillis) : new Date();

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        String formattedDateTime = sdf.format(transactionDate);

        binding.tvReceiptDateTime.setText(formattedDateTime);
        // 3. Done Button -> Pop back directly to Dashboard (SecondFragment)
        binding.btnDone.setOnClickListener(v -> {
            // DO NOT use navigate() here.
            // popBackStack clears the transfer screens and wakes up your original SecondFragment.
            NavHostFragment.findNavController(TransactionReceiptFragment.this)
                    .popBackStack(R.id.SecondFragment, false);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}