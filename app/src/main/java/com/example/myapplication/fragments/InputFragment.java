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

public class InputFragment extends Fragment {

    EditText edtPhone, edtCurrentPoint, edtNewPoint, edtNote;
    Button btnSave, btnSaveNext;
    CustomerDAO dao;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_input, container, false);

        edtPhone = view.findViewById(R.id.etPhone);
        edtCurrentPoint = view.findViewById(R.id.etCurrentPoint);
        edtNewPoint = view.findViewById(R.id.etNewPoint);
        edtNote = view.findViewById(R.id.edtNote);
        btnSave = view.findViewById(R.id.btnSave);
        btnSaveNext = view.findViewById(R.id.btnSaveNext);

        dao = new CustomerDAO(getContext());

        edtPhone.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) loadCustomer();
        });

        btnSave.setOnClickListener(v -> savePoint());
        btnSaveNext.setOnClickListener(v -> {
            savePoint();
            edtPhone.setText("");
            edtNewPoint.setText("");
        });

        return view;
    }

    private void loadCustomer() {
        String phone = edtPhone.getText().toString();

        Customer c = dao.getCustomer(phone);
        if (c != null) edtCurrentPoint.setText(String.valueOf(c.getPoint()));
        else edtCurrentPoint.setText("0");
    }

    private void savePoint() {
        String phone = edtPhone.getText().toString();
        int add = Integer.parseInt(edtNewPoint.getText().toString());
        String note = edtNote.getText().toString();

        boolean ok = dao.addPoint(phone, add, note);

        Toast.makeText(getContext(), ok ? "Saved!" : "Error!", Toast.LENGTH_SHORT).show();
    }
}
