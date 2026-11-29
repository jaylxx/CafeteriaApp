package com.example.cafeteriaapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.cafeteriaapp.R;
import com.example.cafeteriaapp.databinding.ItemFoodItemBinding;
import com.example.cafeteriaapp.model.FoodItem;

import java.util.ArrayList;

public class FoodItemAdapter extends ArrayAdapter<FoodItem> {

    public FoodItemAdapter(Context context, ArrayList<FoodItem> foodItems) {
        super(context, 0, foodItems);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ItemFoodItemBinding binding;
        if (convertView == null) {
            binding = ItemFoodItemBinding.inflate(LayoutInflater.from(getContext()), parent, false);
            convertView = binding.getRoot();
        } else {
            binding = ItemFoodItemBinding.bind(convertView);
        }

        FoodItem item = getItem(position);

        binding.tvName.setText(item.getName());

        double price = item.getPrice();
        if (price == (int) price) {
            binding.tvPrice.setText((int) price + " ₪");
        } else {
            binding.tvPrice.setText(String.format("%.2f ₪", price));
        }

        if (item.isAvailable()) {
            binding.tvAvailable.setText("זמין");
            binding.tvAvailable.setBackgroundResource(R.drawable.chip_available);
            binding.tvAvailable.setTextColor(getContext().getColor(R.color.green));
        } else {
            binding.tvAvailable.setText("אזל");
            binding.tvAvailable.setBackgroundResource(R.drawable.chip_unavailable);
            binding.tvAvailable.setTextColor(getContext().getColor(R.color.red));
        }

        return convertView;
    }
}
