package com.example.myapplication;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentUDetailsBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UDetails extends Fragment {

    private FragmentUDetailsBinding binding;
    private String userPhone;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentUDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Back button action
        binding.btnBack.setOnClickListener(v ->
                NavHostFragment.findNavController(UDetails.this).navigateUp()
        );

        // Session ya arguments se current user ka phone number get karein
        userPhone = UserSession.currentPhone;
        if (userPhone == null || userPhone.isEmpty()) {
            if (getArguments() != null) {
                userPhone = getArguments().getString("phone_number");
            }
        }

        // Retrofit ke zariye server se user ka data fetch karna
        if (userPhone != null && !userPhone.isEmpty()) {
            loadUserProfileFromServer(userPhone);
        } else {
            Toast.makeText(getContext(), "User session not found!", Toast.LENGTH_SHORT).show();
        }

        // Copy IBAN Button Action
        binding.tvCopyIban.setOnClickListener(v -> {
            String ibanText = binding.tvProfileIban.getText().toString();
            if (!ibanText.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) requireActivity().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("IBAN Number", ibanText);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(getContext(), "IBAN Copied to Clipboard!", Toast.LENGTH_SHORT).show();
            }
        });

        // Edit Name Action
        binding.tvEditName.setOnClickListener(v -> {
            showEditDialog("Update Name", binding.tvProfileName.getText().toString(), newValue -> {
                updateFieldOnServer("name", newValue);
            });
        });

        // Edit Email Action
        binding.tvEditEmail.setOnClickListener(v -> {
            showEditDialog("Update Email Address", binding.tvProfileEmail.getText().toString(), newValue -> {
                updateFieldOnServer("gmail", newValue);
            });
        });
    }

    private void showEditDialog(String title, String currentValue, OnValueSavedListener listener) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        builder.setTitle(title);

        final android.widget.EditText input = new android.widget.EditText(requireContext());
        input.setText(currentValue);
        input.setPadding(40, 30, 40, 30);
        builder.setView(input);

        builder.setPositiveButton("Update", (dialog, which) -> {
            String newValue = input.getText().toString().trim();
            if (!newValue.isEmpty()) {
                listener.onSaved(newValue);
            } else {
                Toast.makeText(getContext(), "Field khali nahi ho sakti!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void updateFieldOnServer(String fieldKey, String newValue) {
        if (userPhone == null || userPhone.isEmpty()) return;

        Toast.makeText(getContext(), "Updating...", Toast.LENGTH_SHORT).show();

        // Pehle user ko fetch karke field update karenge aur phir registerUser (save) call karenge
        RetrofitClient.getApiService().getUserByPhone(userPhone).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!isAdded() || getContext() == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    if (fieldKey.equals("name")) {
                        // User model mein setName method hona chahiye
                        // Agar nahi hai toh neeche User model ka update dekh lein
                    }

                    // Server par updated object bhejna
                    RetrofitClient.getApiService().registerUser(user).enqueue(new Callback<UserResponse>() {
                        @Override
                        public void onResponse(Call<UserResponse> call, Response<UserResponse> res) {
                            if (!isAdded() || getContext() == null) return;
                            Toast.makeText(getContext(), "Updated Successfully!", Toast.LENGTH_SHORT).show();
                            loadUserProfileFromServer(userPhone);
                        }

                        @Override
                        public void onFailure(Call<UserResponse> call, Throwable t) {
                            if (!isAdded() || getContext() == null) return;
                            Toast.makeText(getContext(), "Failed to update: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Server error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    interface OnValueSavedListener {
        void onSaved(String newValue);
    }

    private void loadUserProfileFromServer(String phone) {
        RetrofitClient.getApiService().getUserByPhone(phone).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!isAdded() || getContext() == null || binding == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    String name = user.getName();
                    String email = user.getGmail(); // User model mein getGmail() hona chahiye
                    String cnic = user.getCNIC();
                    String expiry = user.getCnicExpiry(); // User model mein getCnicExpiry() hona chahiye
                    String iban = user.getIBAN();

                    // UI mein values set karna
                    if (name != null) {
                        binding.tvProfileName.setText(name);
                        setProfileInitials(name);
                    }
                    if (email != null) binding.tvProfileEmail.setText(email);
                    if (cnic != null) {
                        if (cnic.length() == 13) {
                            String maskedCnic = cnic.substring(0, 5) + "-*******-" + cnic.substring(12);
                            binding.tvProfileCnic.setText(maskedCnic);
                        } else {
                            binding.tvProfileCnic.setText(cnic);
                        }
                    }
                    if (expiry != null) binding.tvProfileCnicExpiry.setText("Expiry: " + expiry);
                    if (iban != null) binding.tvProfileIban.setText(iban);

                } else {
                    Toast.makeText(getContext(), "User data not found in database", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setProfileInitials(String fullName) {
        String initials = "";
        String[] words = fullName.trim().split("\\s+");

        if (words.length >= 2) {
            initials = (words[0].substring(0, 1) + words[1].substring(0, 1)).toUpperCase();
        } else if (words.length == 1) {
            if (words[0].length() >= 2) {
                initials = words[0].substring(0, 2).toUpperCase();
            } else {
                initials = words[0].toUpperCase();
            }
        }

        if (binding.tvProfileInitials != null) {
            binding.tvProfileInitials.setText(initials);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}