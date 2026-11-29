package com.example.cafeteriaapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.databinding.ActivityFoodItemListBinding;
import com.example.cafeteriaapp.model.FoodItem;

import java.util.ArrayList;

public class FoodItemListActivity extends AppCompatActivity {

    ActivityFoodItemListBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFoodItemListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ArrayList<FoodItem> foodItems = new ArrayList<>();
        foodItems.add(new FoodItem("נקניקיה", "כריכים", 18, 5, true));
        foodItems.add(new FoodItem("טוסט גבינה", "כריכים", 14, 4, true));
        foodItems.add(new FoodItem("פיצה משולש", "מאפים", 12, 3, true));
        foodItems.add(new FoodItem("בורקס תפוחי אדמה", "מאפים", 9, 2, false));
        foodItems.add(new FoodItem("סלט ירקות", "סלטים", 16, 5, true));
        foodItems.add(new FoodItem("שוקו", "שתייה", 7, 1, true));

        ArrayAdapter<FoodItem> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, foodItems);
        binding.lvFoodItems.setAdapter(adapter);
    }
}
