package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class BillPaymentBottomSheet extends BottomSheetDialogFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bill_payment_bottom_sheet, container, false);

        // Electricity par click karne par
        view.findViewById(R.id.layoutElectricity).setOnClickListener(v -> {
            dismiss(); // Bottom sheet ko band kar dein

            try {
                // Aapke Nav Graph ka electricity/utility bill wala action
                NavHostFragment.findNavController(BillPaymentBottomSheet.this)
                        .navigate(R.id.action_SecondFragment_to_utilityBillsec);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        return view;
    }
}