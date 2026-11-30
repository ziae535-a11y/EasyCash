package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentResetPasswordBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPassword extends Fragment {

    private FragmentResetPasswordBinding binding;
    private String userPhone;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentResetPasswordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Previous fragment se pass kiya gaya phone number receive karein
        if (getArguments() != null) {
            userPhone = getArguments().getString("phone_number");
        }

        // Agar bundle se phone na mile toh fallback session se utha lein
        if (userPhone == null || userPhone.isEmpty()) {
            userPhone = UserSession.currentPhone;
        }

        if (binding.btnUpdatePin != null) {
            binding.btnUpdatePin.setOnClickListener(v -> {
                String newPin = (binding.etNewPin != null && binding.etNewPin.getText() != null)
                        ? binding.etNewPin.getText().toString().trim() : "";
                String confirmPin = (binding.etConfirmPin != null && binding.etConfirmPin.getText() != null)
                        ? binding.etConfirmPin.getText().toString().trim() : "";

                // Validations
                if (newPin.isEmpty() || newPin.length() < 4) {
                    if (binding.newPinInputLayout != null) {
                        binding.newPinInputLayout.setError("Enter valid 4-digit MPIN");
                    }
                    return;
                }

                if (!newPin.equals(confirmPin)) {
                    if (binding.confirmPinInputLayout != null) {
                        binding.confirmPinInputLayout.setError("PINs do not match");
                    }
                    return;
                }

                if (userPhone == null || userPhone.isEmpty()) {
                    Toast.makeText(getContext(), "Error: Phone number not found. Please try again.", Toast.LENGTH_LONG).show();
                    return;
                }

                // Retrofit ke zariye MongoDB server par PIN update karna
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Updating MPIN...", Toast.LENGTH_SHORT).show();

                // Pehle user ko fetch karke uska PIN change kar ke dobara save karenge (PUT/PATCH request)
                RetrofitClient.getApiService().getUserByPhone(userPhone).enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> response) {
                        if (!isAdded() || getContext() == null) return;

                        if (response.isSuccessful() && response.body() != null) {
                            User user = response.body();
                            user.setPin(newPin); // User model mein setPin method hona zaroori hai

                            // Server par updated user object bhejna
                            RetrofitClient.getApiService().registerUser(user).enqueue(new Callback<UserResponse>() {
                                @Override
                                public void onResponse(Call<UserResponse> call, Response<UserResponse> res) {
                                    if (!isAdded() || getContext() == null) return;
                                    Toast.makeText(getContext(), "MPIN Updated Successfully!", Toast.LENGTH_LONG).show();

                                    try {
                                        NavHostFragment.findNavController(ResetPassword.this)
                                                .navigate(R.id.action_restpassword_to_FirstFragment);
                                    } catch (Exception e) {
                                        NavHostFragment.findNavController(ResetPassword.this).popBackStack();
                                    }
                                }

                                @Override
                                public void onFailure(Call<UserResponse> call, Throwable t) {
                                    if (!isAdded() || getContext() == null) return;
                                    Toast.makeText(getContext(), "Failed to update: " + t.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                        } else {
                            Toast.makeText(getContext(), "User not found on server", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        if (!isAdded() || getContext() == null) return;
                        Toast.makeText(getContext(), "Server error: " + t.getMessage(), Toast.LENGTH_LONG).show();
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