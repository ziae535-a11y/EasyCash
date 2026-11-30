package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentResetCodeBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;

public class RestCodeFragment extends Fragment {

    private FragmentResetCodeBinding binding;
    private String verificationId;
    private String userPhone;

    // Registration ka data jo peeche se aaye ga
    private String regName, regCnic, regDob, regCnicExpiry, regGmail, regPin;
    private boolean isRegistration = false;

    private FirebaseAuth mAuth;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentResetCodeBinding.inflate(inflater, container, false);
        mAuth = FirebaseAuth.getInstance();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bundle se data get karna
        if (getArguments() != null) {
            verificationId = getArguments().getString("verification_id");
            userPhone = getArguments().getString("phone_number");

            regName = getArguments().getString("name");
            if (regName != null && !regName.isEmpty()) {
                isRegistration = true;
                regCnic = getArguments().getString("cnic");
                regDob = getArguments().getString("dob");
                regCnicExpiry = getArguments().getString("cnic_expiry");
                regGmail = getArguments().getString("gmail");
                regPin = getArguments().getString("pin"); // User ka set kiya hua MPIN
            }
        }

        if (binding.btnVerifyCode != null) {
            binding.btnVerifyCode.setOnClickListener(v -> {
                String code = (binding.etOtpCode != null && binding.etOtpCode.getText() != null)
                        ? binding.etOtpCode.getText().toString().trim() : "";

                if (code.isEmpty() || code.length() < 6) {
                    if (binding.otpInputLayout != null) {
                        binding.otpInputLayout.setError("Enter valid 6-digit code");
                    }
                    return;
                }

                if (verificationId != null) {
                    PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
                    signInWithPhoneAuthCredential(credential);
                } else {
                    Toast.makeText(getContext(), "Verification session expired. Try again.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(requireActivity(), task -> {
                    if (!isAdded() || getContext() == null) return;

                    if (task.isSuccessful()) {
                        Toast.makeText(getContext(), "Phone Verified Successfully!", Toast.LENGTH_SHORT).show();

                        if (isRegistration) {
                            // Agar user register ho raha hai, toh Retrofit ke zariye MongoDB mein save karein
                            saveNewUserToServer();
                        } else {
                            // Agar sirf password reset hai, toh reset password screen par bhejein
                            NavHostFragment.findNavController(RestCodeFragment.this)
                                    .navigate(R.id.resetpassword);
                        }

                    } else {
                        Toast.makeText(getContext(), "Verification Failed: Invalid Code", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveNewUserToServer() {
        // Unique IBAN generate karna
        String generatedIban = "PK68ECMA" + userPhone.replaceAll("[^0-9]", "") + "75030";
        if (generatedIban.length() > 24) {
            generatedIban = generatedIban.substring(0, 24);
        }

        // User Model object banana
        User newUser = new User();
        newUser.setName(regName);
        newUser.setPhone(userPhone);
        newUser.setCNIC(regCnic);
        newUser.setDob(regDob);
        newUser.setCnicExpiry(regCnicExpiry);
        newUser.setGmail(regGmail);
        newUser.setPin(regPin != null ? regPin : "1234");
        newUser.setBalance(0.0);
        newUser.setIBAN(generatedIban);

        ApiService apiService = RetrofitClient.getApiService();
        retrofit2.Call<UserResponse> call = apiService.registerUser(newUser);

        call.enqueue(new retrofit2.Callback<UserResponse>() {
            @Override
            public void onResponse(retrofit2.Call<UserResponse> call, retrofit2.Response<UserResponse> response) {
                if (!isAdded() || getContext() == null) return;

                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Account Registered Successfully! Please Sign In.", Toast.LENGTH_LONG).show();
                    NavHostFragment.findNavController(RestCodeFragment.this)
                            .popBackStack(R.id.FirstFragment, false);
                } else {
                    Toast.makeText(getContext(), "Server Error: Registration Failed", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<UserResponse> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}