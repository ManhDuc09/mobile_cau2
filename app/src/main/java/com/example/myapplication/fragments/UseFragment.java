package com.example.myapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.myapplication.DAO.CustomerDAO;
import com.example.myapplication.R;
import com.example.myapplication.model.Customer;

public class UseFragment extends Fragment {

    EditText etPhone, etCurrentPoint, etUsePoint;
    Button btnSaveUse;

    CustomerDAO dao;

    public UseFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_use, container, false);

        etPhone = view.findViewById(R.id.etPhone);
        etCurrentPoint = view.findViewById(R.id.etCurrentPoint);
        etUsePoint = view.findViewById(R.id.etUsePoint);
        btnSaveUse = view.findViewById(R.id.btnSaveUse);

        dao = new CustomerDAO(getContext());

        // 1) When phone loses focus, find customer
        etPhone.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) checkCustomer();
        });

        // 2) Show toast when tapping uneditable use point field
        etUsePoint.setOnClickListener(v ->
                Toast.makeText(getContext(), "Use Point is auto-generated, you can't edit it!", Toast.LENGTH_SHORT).show()
        );

        btnSaveUse.setOnClickListener(v -> usePoint());

        return view;
    }

    private void checkCustomer() {
        String phone = etPhone.getText().toString().trim();
        if (phone.isEmpty()) return;

        Customer c = dao.getCustomer(phone);

        if (c != null) {
            etCurrentPoint.setText(String.valueOf(c.getPoint()));
        } else {
            etCurrentPoint.setText("0");
            Toast.makeText(getContext(), "Phone number not found!", Toast.LENGTH_SHORT).show();
        }
    }


    private void usePoint() {
        try {
            String phone = etPhone.getText().toString().trim();

            if (phone.isEmpty()) {
                Toast.makeText(getContext(), "Enter phone number!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if phone exists in database
            Customer c = dao.getCustomer(phone);
            if (c == null) {
                Toast.makeText(getContext(), "Phone number not found!", Toast.LENGTH_SHORT).show();
                return;
            }

            int current = c.getPoint(); // Use real DB value (not text)
            int use = Integer.parseInt(etUsePoint.getText().toString());

            if (use <= 0) {
                Toast.makeText(getContext(), "Invalid point amount!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (use > current) {
                Toast.makeText(getContext(), "Not enough points!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = dao.usePoint(phone, use, "");

            Toast.makeText(getContext(), ok ? "Updated!" : "Error!", Toast.LENGTH_SHORT).show();

            if (ok) {
                etUsePoint.setText("");
                checkCustomer(); // refresh
            }

        } catch (Exception e) {
            Toast.makeText(getContext(), "Invalid number!", Toast.LENGTH_SHORT).show();
        }
    }
}
