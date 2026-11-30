package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentFourthBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FourthFragment extends Fragment {

    private FragmentFourthBinding binding;
    private String fetchedReceiverName = "";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFourthBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnBack.setOnClickListener(v ->
                NavHostFragment.findNavController(FourthFragment.this).navigateUp()
        );

        // 1. TextWatcher: Query MongoDB Server via Retrofit on typing Phone Number
        binding.etReceiverPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String inputPhone = s.toString().trim();

                if (inputPhone.length() == 11) {
                    // Retrofit call to get user by phone from MongoDB server
                    RetrofitClient.getApiService().getUserByPhone(inputPhone).enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call, Response<User> response) {
                            if (!isAdded() || getContext() == null) return;

                            if (response.isSuccessful() && response.body() != null) {
                                User user = response.body();
                                fetchedReceiverName = user.getName();
                                binding.etReceiverName.setText(fetchedReceiverName != null ? fetchedReceiverName : "User");
                                binding.receiverPhoneLayout.setError(null);
                            } else {
                                binding.etReceiverName.setText("");
                                binding.receiverPhoneLayout.setError("Account not found on EasyCash");
                            }
                        }

                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            if (isAdded() && getContext() != null) {
                                binding.etReceiverName.setText("");
                                binding.receiverPhoneLayout.setError("Error fetching user");
                            }
                        }
                    });
                } else {
                    binding.etReceiverName.setText("");
                    binding.receiverPhoneLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 2. Send Money Click Logic
        binding.btnSendMoney.setOnClickListener(v -> {
            String phone = binding.etReceiverPhone.getText() != null ? binding.etReceiverPhone.getText().toString().trim() : "";
            String amountStr = binding.etAmount.getText() != null ? binding.etAmount.getText().toString().trim() : "";

            if (phone.isEmpty()) {
                binding.receiverPhoneLayout.setError("Enter phone number");
                return;
            }

            if (phone.equals(UserSession.currentPhone)) {
                binding.receiverPhoneLayout.setError("Cannot transfer to your own account");
                return;
            }

            if (amountStr.isEmpty()) {
                binding.amountLayout.setError("Enter amount");
                return;
            }

            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                binding.amountLayout.setError("Amount must be greater than 0");
                return;
            }

            String displayName = fetchedReceiverName.isEmpty() ? "EasyCash User" : fetchedReceiverName;
            String displayReceiver = displayName + " (" + phone + ")";

            Bundle bundle = new Bundle();
            bundle.putString("receiver_phone", displayReceiver);
            bundle.putString("raw_receiver_phone", phone);
            bundle.putDouble("transfer_amount", amount);

            NavHostFragment.findNavController(FourthFragment.this)
                    .navigate(R.id.action_fourthFragment_to_transactionComfirmation, bundle);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}