package com.example.myapplication.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.ViewHolder> {

    private List<Customer> list;
    private Context context;

    public CustomerAdapter(List<Customer> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_customer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Customer c = list.get(position);

        holder.tvPhone.setText("Phone: " + c.getPhone());
        holder.tvPoints.setText("Points: " + c.getPoint());
        holder.tvCreated.setText("Created: " + c.getCreatedAt());
        holder.tvUpdated.setText("Updated: " + c.getUpdatedAt());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvPhone, tvPoints, tvCreated, tvUpdated;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvPoints = itemView.findViewById(R.id.tvPoints);
            tvCreated = itemView.findViewById(R.id.tvCreated);
            tvUpdated = itemView.findViewById(R.id.tvUpdated);
        }
    }
}
