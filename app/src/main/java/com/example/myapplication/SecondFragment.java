package com.example.myapplication;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentSecondBinding;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentSecondBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Back Button Intercept & Exit Dialog ---
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Exit App")
                        .setMessage("Do you want to exit?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", (dialog, which) -> {
                            requireActivity().finish(); // App band kar dega
                        })
                        .setNegativeButton("No", (dialog, which) -> {
                            dialog.dismiss(); // Dialog box band kar dega
                        })
                        .show();
            }
        });

        updateUserInfo();
        fetchUserDataFromServer();

        // Profile icon click par UDetails (Profile) screen par jane ke liye action
        if (binding.cardProfile != null) {
            binding.cardProfile.setOnClickListener(v -> navigateWithLoading(R.id.action_SecondFragment_to_UDetails));
        }

        // Navigation Actions with JazzCash Style Loading Effect
        if (binding.tvSeeAll != null) {
            binding.tvSeeAll.setOnClickListener(v -> navigateWithLoading(R.id.action_SecondFragment_to_thirdFragment));
        }

        if (binding.sendmoney != null) {
            binding.sendmoney.setOnClickListener(v -> navigateWithLoading(R.id.action_SecondFragment_to_fourthFragment));
        }

        if (binding.paybills != null) {
            binding.paybills.setOnClickListener(v -> {
                BillPaymentBottomSheet bottomSheet = new BillPaymentBottomSheet();
                bottomSheet.show(getParentFragmentManager(), "BillPaymentBottomSheet");
            });
        }
    }

    // --- Loading effect ke sath navigate karne ke liye ---
    private void navigateWithLoading(int actionId) {
        if (binding.fullScreenLoader != null) {
            binding.fullScreenLoader.setVisibility(View.VISIBLE);
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isAdded() && getContext() != null) {
                if (binding.fullScreenLoader != null) {
                    binding.fullScreenLoader.setVisibility(View.GONE);
                }
                NavHostFragment.findNavController(SecondFragment.this).navigate(actionId);
            }
        }, 400);
    }

    private void updateUserInfo() {
        if (binding == null) return;

        if (UserSession.currentName != null && !UserSession.currentName.isEmpty()) {
            if (binding.textView != null) {
                binding.textView.setText("Hi, " + UserSession.currentName + "\uD83D\uDC4B");
            }
            setDashboardInitials(UserSession.currentName);
        }

        if (binding.tvAccountNum != null) {
            binding.tvAccountNum.setText(UserSession.currentPhone);
        }
    }

    private void fetchUserDataFromServer() {
        if (UserSession.currentPhone == null || UserSession.currentPhone.trim().isEmpty()) return;

        String phoneId = UserSession.currentPhone.trim();

        // Retrofit ke zariye MongoDB server se latest user data (Balance & Name) fetch karna
        RetrofitClient.getApiService().getUserByPhone(phoneId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!isAdded() || getContext() == null || binding == null) return;

                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    // Live Name Update
                    String liveName = user.getName();
                    if (liveName != null && !liveName.isEmpty()) {
                        UserSession.currentName = liveName;
                        if (binding.textView != null) {
                            binding.textView.setText("Hi, " + liveName + "\uD83D\uDC4B");
                        }
                        setDashboardInitials(liveName);
                    }

                    // Live Balance Update
                    double liveBalance = user.getBalance();
                    if (binding.tvBalance != null) {
                        binding.tvBalance.setText(String.format("Rs. %,.2f", liveBalance));
                    }
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Handle failure quietly or show toast if needed
            }
        });
    }

    private void setDashboardInitials(String fullName) {
        if (fullName == null || fullName.isEmpty()) return;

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

        if (binding != null && binding.tvProfileInitials != null) {
            binding.tvProfileInitials.setText(initials);
        }
        if (binding.cardProfile != null) {
            binding.cardProfile.setOnClickListener(v -> navigateWithLoading(R.id.action_SecondFragment_to_UDetails));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}