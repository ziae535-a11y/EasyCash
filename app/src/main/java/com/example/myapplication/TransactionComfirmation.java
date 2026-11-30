package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentTransactionComfirmationBinding;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransactionComfirmation extends Fragment {

    private FragmentTransactionComfirmationBinding binding;
    private double transferAmount = 0.0;
    private String receiverPhone = "";
    private String rawReceiverPhone = "";

    private String generateRandomTID() {
        Random random = new Random();
        StringBuilder tid = new StringBuilder();
        for (int i = 0; i < 14; i++) {
            tid.append(random.nextInt(10));
        }
        return tid.toString();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentTransactionComfirmationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Get arguments passed from the previous screen
        if (getArguments() != null) {
            receiverPhone = getArguments().getString("receiver_phone", "");
            rawReceiverPhone = getArguments().getString("raw_receiver_phone", "");
            transferAmount = getArguments().getDouble("transfer_amount", 0.0);
        }

        // 2. Set the UI text using the correct 'binding' references
        if (binding.tvConfirmPhone != null) {
            binding.tvConfirmPhone.setText(receiverPhone);
        }
        if (binding.tvConfirmAmount != null) {
            binding.tvConfirmAmount.setText(String.format("Rs. %,.2f", transferAmount));
        }

        // 3. Fix the Back Button
        if (binding.btnBack != null) {
            binding.btnBack.setOnClickListener(v ->
                    NavHostFragment.findNavController(TransactionComfirmation.this).navigateUp()
            );
        }

        // 4. Fix the Confirm Button
        if (binding.btnConfirm != null) {
            binding.btnConfirm.setOnClickListener(v -> {
                // Disable the button to prevent double-clicks
                binding.btnConfirm.setEnabled(false);
                executeBackendTransfer();
            });
        }
    }

    private void executeBackendTransfer() {
        if (UserSession.currentPhone == null || UserSession.currentPhone.isEmpty()) {
            Toast.makeText(getContext(), "Session expired. Please login again.", Toast.LENGTH_SHORT).show();
            if (binding != null && binding.btnConfirm != null) {
                binding.btnConfirm.setEnabled(true);
            }
            return;
        }

        String targetReceiverPhone = (rawReceiverPhone != null && !rawReceiverPhone.trim().isEmpty())
                ? rawReceiverPhone.trim().replaceAll("\\s+", "")
                : receiverPhone.trim().replaceAll("\\s+", "");

        String generatedTID = generateRandomTID();
        String type = (rawReceiverPhone != null && !rawReceiverPhone.isEmpty()) ? "MONEY_TRANSFER" : "BILL_PAYMENT";

        // Request Map banakar server par bhejna
        Map<String, Object> transferMap = new HashMap<>();
        transferMap.put("senderPhone", UserSession.currentPhone);
        transferMap.put("receiverPhone", targetReceiverPhone);
        transferMap.put("amount", transferAmount);
        transferMap.put("tid", generatedTID);
        transferMap.put("type", type);

        // Retrofit ke zariye server par transfer request bhejna
        RetrofitClient.getApiService().transferMoney(transferMap).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (!isAdded() || getContext() == null) return;

                if (response.isSuccessful()) {
                    if (getView() != null) {
                        getView().post(() -> {
                            if (isAdded() && !isDetached()) {
                                Bundle receiptBundle = new Bundle();
                                receiptBundle.putString("tid", generatedTID);
                                receiptBundle.putString("receiver_phone", receiverPhone);
                                receiptBundle.putDouble("amount", transferAmount);

                                try {
                                    NavHostFragment.findNavController(TransactionComfirmation.this)
                                            .navigate(R.id.transactionReceiptFragment, receiptBundle);
                                } catch (Exception e1) {
                                    Toast.makeText(getContext(), "Transfer Successful!", Toast.LENGTH_SHORT).show();
                                    NavHostFragment.findNavController(TransactionComfirmation.this).navigateUp();
                                }
                            }
                        });
                    }
                } else {
                    Toast.makeText(getContext(), "Transfer Failed: Server error", Toast.LENGTH_LONG).show();
                    if (binding != null && binding.btnConfirm != null) {
                        binding.btnConfirm.setEnabled(true);
                    }
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    if (binding != null && binding.btnConfirm != null) {
                        binding.btnConfirm.setEnabled(true);
                    }
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}