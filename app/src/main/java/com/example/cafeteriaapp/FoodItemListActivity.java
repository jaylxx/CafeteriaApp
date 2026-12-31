package com.example.cafeteriaapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.cafeteriaapp.adapter.FoodItemAdapter;
import com.example.cafeteriaapp.databinding.ActivityFoodItemListBinding;
import com.example.cafeteriaapp.model.FoodItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class FoodItemListActivity extends AppCompatActivity {

    ActivityFoodItemListBinding binding;
    private ArrayList<FoodItem> foodItems;
    private FoodItemAdapter adapter;
    private DatabaseReference foodItemsRef;
    private ValueEventListener foodItemsListener;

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

        foodItems = new ArrayList<>();
        adapter = new FoodItemAdapter(this, foodItems);
        binding.lvFoodItems.setAdapter(adapter);

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        foodItemsRef = database.getReference("foodItems");
        foodItemsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                foodItems.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    FoodItem item = child.getValue(FoodItem.class);
                    if (item != null) {
                        item.setKey(child.getKey());
                        foodItems.add(item);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FoodItemListActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        foodItemsRef.addValueEventListener(foodItemsListener);

        binding.lvFoodItems.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                FoodItem selected = foodItems.get(position);
                Intent intent = new Intent(FoodItemListActivity.this, FoodItemDetailsActivity.class);
                intent.putExtra("foodItem", selected);
                startActivity(intent);
            }
        });

        binding.btnAdd.setVisibility(View.GONE);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        database.getReference("workers").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (Boolean.TRUE.equals(snapshot.getValue())) {
                    binding.btnAdd.setVisibility(View.VISIBLE);
                    setDeleteListener();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FoodItemListActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FoodItemListActivity.this, AddFoodItemActivity.class);
                startActivity(intent);
            }
        });
    }

    private void setDeleteListener() {
        binding.lvFoodItems.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                FoodItem item = foodItems.get(position);
                foodItemsRef.child(item.getKey()).removeValue();
                return true;
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        foodItemsRef.removeEventListener(foodItemsListener);
    }
}
