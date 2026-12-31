package com.example.cafeteriaapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.cafeteriaapp.R;
import com.example.cafeteriaapp.databinding.ItemOrderBinding;
import com.example.cafeteriaapp.model.Order;

import java.util.ArrayList;

public class OrderAdapter extends ArrayAdapter<Order> {

    public OrderAdapter(Context context, ArrayList<Order> orders) {
        super(context, 0, orders);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ItemOrderBinding binding;
        if (convertView == null) {
            binding = ItemOrderBinding.inflate(LayoutInflater.from(getContext()), parent, false);
            convertView = binding.getRoot();
        } else {
            binding = ItemOrderBinding.bind(convertView);
        }

        Order order = getItem(position);

        binding.tvCustomer.setText(order.getCustomerName());
        binding.tvBreak.setText("הפסקה " + order.getBreakNumber());
        binding.tvTime.setText(order.getBreakTime());
        binding.tvItems.setText(order.getItemsText());
        showStatus(binding.tvStatus, order.getStatus());

        return convertView;
    }

    public static void showStatus(TextView tvStatus, String status) {
        tvStatus.setText(status);
        if ("מוכנה".equals(status)) {
            tvStatus.setBackgroundResource(R.drawable.chip_available);
            tvStatus.setTextColor(tvStatus.getContext().getColor(R.color.green));
        } else if ("בהכנה".equals(status)) {
            tvStatus.setBackgroundResource(R.drawable.chip_barely);
            tvStatus.setTextColor(tvStatus.getContext().getColor(R.color.orange));
        } else {
            tvStatus.setBackgroundResource(R.drawable.chip_over);
            tvStatus.setTextColor(tvStatus.getContext().getColor(R.color.gray));
        }
    }
}
