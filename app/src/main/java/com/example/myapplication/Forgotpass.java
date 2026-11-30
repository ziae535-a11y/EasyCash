package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentForgotpassBinding;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Forgotpass extends Fragment {

    private FragmentForgotpassBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentForgotpassBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Back button actions
        binding.btnBack.setOnClickListener(v ->
                NavHostFragment.findNavController(Forgotpass.this).navigateUp()
        );

        binding.tvBackToLogin.setOnClickListener(v ->
                NavHostFragment.findNavController(Forgotpass.this).navigateUp()
        );

        // Verify Details and Send Reset Code
        binding.btnVerifyAndSend.setOnClickListener(v -> {
            String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
            String cnic = binding.etCnic.getText() != null ? binding.etCnic.getText().toString().trim() : "";
            String dob = binding.etDob.getText() != null ? binding.etDob.getText().toString().trim() : "";

            // Validations
            if (phone.isEmpty()) {
                binding.phoneInputLayout.setError("Enter phone number");
                return;
            } else { binding.phoneInputLayout.setError(null); }

            if (cnic.isEmpty()) {
                binding.cnicInputLayout.setError("Enter CNIC");
                return;
            } else { binding.cnicInputLayout.setError(null); }

            if (dob.isEmpty()) {
                binding.dobInputLayout.setError("Enter Date of Birth");
                return;
            } else { binding.dobInputLayout.setError(null); }

            // Button disable kardo taake multiple clicks na hon
            binding.btnVerifyAndSend.setEnabled(false);
            Toast.makeText(getContext(), "Verifying details...", Toast.LENGTH_SHORT).show();

            // Retrofit ke zariye MongoDB server se details match karna
            RetrofitClient.getApiService().getUserByPhone(phone).enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (!isAdded() || getContext() == null) return;

                    if (response.isSuccessful() && response.body() != null) {
                        User user = response.body();
                        String dbCnic = user.getCNIC();
                        String dbDob = user.getDob();

                        // Check agar details match karti hain
                        if (dbCnic != null && dbCnic.equals(cnic) && dbDob != null && dbDob.equals(dob)) {
                            // Match successful, OTP send karein
                            sendVerificationCode(phone);
                        } else {
                            Toast.makeText(getContext(), "Verification failed! Incorrect CNIC or DOB.", Toast.LENGTH_LONG).show();
                            binding.btnVerifyAndSend.setEnabled(true);
                        }
                    } else {
                        Toast.makeText(getContext(), "Account not found for: '" + phone + "'", Toast.LENGTH_LONG).show();
                        binding.btnVerifyAndSend.setEnabled(true);
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    if (isAdded() && getContext() != null) {
                        Toast.makeText(getContext(), "Server Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        binding.btnVerifyAndSend.setEnabled(true);
                    }
                }
            });
        });
    }

    private void sendVerificationCode(String phone) {
        // Format phone number to international standard (+92 for Pakistan)
        final String formattedPhone;
        if (phone.startsWith("0")) {
            formattedPhone = "+92" + phone.substring(1);
        } else if (!phone.startsWith("+")) {
            formattedPhone = "+92" + phone;
        } else {
            formattedPhone = phone;
        }

        Toast.makeText(getContext(), "Details verified! Sending OTP...", Toast.LENGTH_SHORT).show();

        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(com.google.firebase.auth.FirebaseAuth.getInstance())
                        .setPhoneNumber(formattedPhone)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(requireActivity())
                        .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                            @Override
                            public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) { }

                            @Override
                            public void onVerificationFailed(@NonNull FirebaseException e) {
                                if (isAdded() && getContext() != null) {
                                    Toast.makeText(getContext(), "OTP Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    binding.btnVerifyAndSend.setEnabled(true);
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

                                        try {
                                            NavHostFragment.findNavController(Forgotpass.this)
                                                    .navigate(R.id.action_forgotpass_to_restCodeFragment, bundle);
                                        } catch (Exception ex) {
                                            Toast.makeText(getContext(), "Navigation error: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                                        } finally {
                                            binding.btnVerifyAndSend.setEnabled(true);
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