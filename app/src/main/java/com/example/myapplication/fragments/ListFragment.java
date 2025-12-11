package com.example.myapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.DAO.CustomerDAO;
import com.example.myapplication.R;
import com.example.myapplication.adapters.CustomerAdapter;
import com.example.myapplication.model.Customer;

import java.util.ArrayList;
import java.util.List;

public class ListFragment extends Fragment {

    RecyclerView rvCustomerList;
    CustomerDAO dao;
    CustomerAdapter adapter;
    List<Customer> list;

    public ListFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_list, container, false);

        rvCustomerList = view.findViewById(R.id.rvCustomerList);

        dao = new CustomerDAO(requireContext());

        list = dao.getAll(); // <— load from DB

        adapter = new CustomerAdapter(list, requireContext());

        rvCustomerList.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCustomerList.setAdapter(adapter);

        return view;
    }

    // Call this function from InputFragment after save
    public void refreshList() {
        list.clear();
        list.addAll(dao.getAll());
        adapter.notifyDataSetChanged();
    }
}
