package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentRegisterUserBinding;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterUser extends Fragment {

    private FragmentRegisterUserBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentRegisterUserBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Back button action
        binding.btnBack1.setOnClickListener(v ->
                NavHostFragment.findNavController(RegisterUser.this).navigateUp()
        );

        // Register Button & Send OTP action
        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
            String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
            String cnic = binding.etCnic.getText() != null ? binding.etCnic.getText().toString().trim() : "";
            String dob = binding.etDob.getText() != null ? binding.etDob.getText().toString().trim() : "";
            String cnicExpiry = binding.etCnicExpiry.getText() != null ? binding.etCnicExpiry.getText().toString().trim() : "";
            String gmail = binding.etGmail.getText() != null ? binding.etGmail.getText().toString().trim() : "";
            String pin = binding.etPin.getText() != null ? binding.etPin.getText().toString().trim() : "";

            // Simple Validations
            if (name.isEmpty() || phone.isEmpty() || cnic.isEmpty() || dob.isEmpty() || cnicExpiry.isEmpty() || gmail.isEmpty() || pin.isEmpty()) {
                Toast.makeText(getContext(), "Baraye meharbani saari fields fill karein!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (cnic.length() != 13) {
                Toast.makeText(getContext(), "CNIC 13 digits ka hona chahiye", Toast.LENGTH_SHORT).show();
                return;
            }

            if (pin.length() != 4) {
                Toast.makeText(getContext(), "PIN 4 digits ka hona chahiye", Toast.LENGTH_SHORT).show();
                return;
            }

            // Double click se bachne ke liye button disable kar dein
            binding.btnRegister.setEnabled(false);
            Toast.makeText(getContext(), "Checking account...", Toast.LENGTH_SHORT).show();

            // Phone number ko international format (+92) mein convert karna
            final String formattedPhone;
            if (phone.startsWith("0")) {
                formattedPhone = "+92" + phone.substring(1);
            } else if (!phone.startsWith("+")) {
                formattedPhone = "+92" + phone;
            } else {
                formattedPhone = phone;
            }

            // Retrofit ke zariye check karna ke kya phone number pehle se exist karta hai
            RetrofitClient.getApiService().getUserByPhone(phone).enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (!isAdded() || getContext() == null) return;

                    if (response.isSuccessful() && response.body() != null) {
                        Toast.makeText(getContext(), "Dear User! You have already registered in EasyCash. Please Sign in.", Toast.LENGTH_LONG).show();
                        binding.btnRegister.setEnabled(true);
                    } else {
                        // Account nahi mila, ab OTP bhejna shuru karein
                        sendOtpToUser(formattedPhone, name, phone, cnic, dob, cnicExpiry, gmail, pin);
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    if (isAdded() && getContext() != null) {
                        Toast.makeText(getContext(), "Server Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        binding.btnRegister.setEnabled(true);
                    }
                }
            });
        });
    }

    private void sendOtpToUser(String formattedPhone, String name, String phone, String cnic, String dob, String cnicExpiry, String gmail, String pin) {
        Toast.makeText(getContext(), "OTP is Sending", Toast.LENGTH_SHORT).show();

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(com.google.firebase.auth.FirebaseAuth.getInstance())
                .setPhoneNumber(formattedPhone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(requireActivity())
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {}

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        if (isAdded() && getContext() != null) {
                            Toast.makeText(getContext(), "OTP Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            binding.btnRegister.setEnabled(true);
                        }
                    }

                    @Override
                    public void onCodeSent(@NonNull String verificationId, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        super.onCodeSent(verificationId, token);

                        requireActivity().runOnUiThread(() -> {
                            if (isAdded() && getView() != null) {
                                Bundle bundle = new Bundle();
                                bundle.putString("verification_id", verificationId);
                                bundle.putString("phone_number", phone);
                                bundle.putString("name", name);
                                bundle.putString("cnic", cnic);
                                bundle.putString("dob", dob);
                                bundle.putString("cnic_expiry", cnicExpiry);
                                bundle.putString("gmail", gmail);
                                bundle.putString("pin", pin);

                                try {
                                    NavHostFragment.findNavController(RegisterUser.this)
                                            .navigate(R.id.action_registerUser_to_restCodeFragment, bundle);
                                } catch (Exception ex) {
                                    Toast.makeText(getContext(), "Navigation error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                                } finally {
                                    binding.btnRegister.setEnabled(true);
                                }
                            }
                        });
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}