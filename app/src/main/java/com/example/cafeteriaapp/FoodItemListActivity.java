package com.example.cafeteriaapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.cafeteriaapp.adapter.FoodItemAdapter;
import com.example.cafeteriaapp.databinding.ActivityFoodItemListBinding;
import com.example.cafeteriaapp.model.FoodItem;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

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

        binding.toolbar.inflateMenu(R.menu.list_menu);
        binding.toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.action_open_cart) {
                    Intent intent = new Intent(FoodItemListActivity.this, CartActivity.class);
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });

        ArrayList<FoodItem> foodItems = new ArrayList<>();
        foodItems.add(new FoodItem("נקניקיה", "כריכים", 18, 5, true));
        foodItems.add(new FoodItem("טוסט גבינה", "כריכים", 14, 4, true));
        foodItems.add(new FoodItem("פיצה משולש", "מאפים", 12, 3, true));
        foodItems.add(new FoodItem("בורקס תפוחי אדמה", "מאפים", 9, 2, false));
        foodItems.add(new FoodItem("סלט ירקות", "סלטים", 16, 5, true));
        foodItems.add(new FoodItem("שוקו", "שתייה", 7, 1, true));

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference foodItemsRef = database.getReference("foodItems");
        foodItemsRef.child("item1").setValue(foodItems.get(0));
        foodItemsRef.child("item2").setValue(foodItems.get(1));
        foodItemsRef.child("item3").setValue(foodItems.get(2));
        foodItemsRef.child("item4").setValue(foodItems.get(3));
        foodItemsRef.child("item5").setValue(foodItems.get(4));
        foodItemsRef.child("item6").setValue(foodItems.get(5));

        FoodItemAdapter adapter = new FoodItemAdapter(this, foodItems);
        binding.lvFoodItems.setAdapter(adapter);

        binding.lvFoodItems.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                FoodItem selected = foodItems.get(position);
                Intent intent = new Intent(FoodItemListActivity.this, FoodItemDetailsActivity.class);
                intent.putExtra("foodItem", selected);
                startActivity(intent);
            }
        });
    }
}
