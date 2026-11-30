package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.myapplication.databinding.FragmentUtilityBillsecBinding;

public class UtilityBillsec extends Fragment {

    private FragmentUtilityBillsecBinding binding;

    // 12 Electric DISCO Companies List
    private final String[] companies = {
            "K-Electric (KE)",
            "Lahore Electric Supply Company (LESCO)",
            "Islamabad Electric Supply Company (IESCO)",
            "Faisalabad Electric Supply Company (FESCO)",
            "Gujranwala Electric Power Company (GEPCO)",
            "Multan Electric Power Company (MEPCO)",
            "Peshawar Electric Supply Company (PESCO)",
            "Hyderabad Electric Supply Company (HESCO)",
            "Sukkur Electric Power Company (SEPCO)",
            "Quetta Electric Supply Company (QESCO)",
            "Tribal Areas Electric Supply Company (TESCO)",
            "Hazara Electric Supply Company (HAZECO)"
    };

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentUtilityBillsecBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Dropdown Adapter Setup
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                companies
        );
        binding.autoCompleteCompany.setAdapter(adapter);

        // Back Button Listener
        if (binding.btnBack != null) {
            binding.btnBack.setOnClickListener(v ->
                    NavHostFragment.findNavController(UtilityBillsec.this).navigateUp()
            );
        }

        // Proceed to Pay Click Listener
        // Proceed to Pay Click Listener
        binding.btnFetchBill.setOnClickListener(v -> {
            String selectedCompany = binding.autoCompleteCompany.getText().toString();
            String referenceNum = binding.etReferenceNum.getText() != null ? binding.etReferenceNum.getText().toString().trim() : "";

            // 1. Dropdown Validation
            if (selectedCompany.isEmpty()) {
                binding.companyDropdownLayout.setError("Please select a power company");
                return;
            } else {
                binding.companyDropdownLayout.setError(null);
            }

            // 2. Reference Number Validation (14 digits)
            if (referenceNum.length() < 14) {
                binding.referenceInputLayout.setError("Enter a valid 14-digit reference number");
                return;
            } else {
                binding.referenceInputLayout.setError(null);
            }

            // 3. Data Bundle setup
            Bundle bundle = new Bundle();
            bundle.putString("receiver_phone", selectedCompany + " (" + referenceNum + ")");
            bundle.putDouble("transfer_amount", 4250.00); // Dummy electricity bill amount

            // 4. Safe Navigation
            try {
                NavHostFragment.findNavController(UtilityBillsec.this)
                        .navigate(R.id.action_utilityBillsec_to_transactionComfirmation, bundle);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Nav Graph Error: Check Action ID in nav_graph.xml", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}