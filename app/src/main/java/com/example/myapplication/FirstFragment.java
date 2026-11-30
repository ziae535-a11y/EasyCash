package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentFirstBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.tvSignUp.setOnClickListener(v->NavHostFragment.findNavController(FirstFragment.this).navigate(R.id.action_FirstFragment_to_registerUser));

        // Safe Forgot Password Click Listener
        try {
            if (binding.tvForgotPassword != null) {
                binding.tvForgotPassword.setOnClickListener(v -> {
                    try {
                        NavHostFragment.findNavController(FirstFragment.this)
                                .navigate(R.id.action_FirstFragment_to_forgotpass);
                    } catch (Exception ex) {
                        Toast.makeText(getContext(), "Navigation error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        } catch (Exception e) {
            // Ignore UI binding errors
        }

        if (binding.buttonFirst != null) {
            binding.buttonFirst.setOnClickListener(v -> {

                String phone = (binding.PhoneInput != null && binding.PhoneInput.getText() != null)
                        ? binding.PhoneInput.getText().toString().trim() : "";
                String pin = (binding.PasswordInput != null && binding.PasswordInput.getText() != null)
                        ? binding.PasswordInput.getText().toString().trim() : "";

                if (phone.isEmpty()) {
                    Toast.makeText(getContext(), "Please enter phone number", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (pin.isEmpty()) {
                    Toast.makeText(getContext(), "Please enter PIN", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Retrofit ke zariye Node.js server se user fetch karna (MongoDB)
                RetrofitClient.getApiService().getUserByPhone(phone).enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> response) {
                        if (!isAdded() || getContext() == null) return;

                        if (response.isSuccessful() && response.body() != null) {
                            User user = response.body();
                            String dbPin = user.getPin();
                            String dbName = user.getName();

                            if (dbPin != null && dbPin.equals(pin)) {
                                UserSession.currentPhone = phone;
                                UserSession.currentName = dbName != null ? dbName : "User";
                                NavHostFragment.findNavController(FirstFragment.this)
                                        .navigate(R.id.action_FirstFragment_to_SecondFragment);
                            } else {
                                Toast.makeText(getContext(), "Invalid PIN", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getContext(), "Account not found for: '" + phone + "'", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "Server Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}