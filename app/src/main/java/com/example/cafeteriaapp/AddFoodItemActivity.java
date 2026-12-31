package com.example.cafeteriaapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.databinding.ActivityAddFoodItemBinding;
import com.example.cafeteriaapp.model.FoodItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddFoodItemActivity extends AppCompatActivity {

    ActivityAddFoodItemBinding binding;
    private DatabaseReference foodItemsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddFoodItemBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        foodItemsRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("foodItems");

        binding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveFoodItem();
            }
        });
    }

    private void saveFoodItem() {
        String name = binding.etName.getText().toString().trim();
        String category = binding.etCategory.getText().toString().trim();
        String priceText = binding.etPrice.getText().toString().trim();
        String prepTimeText = binding.etPrepTime.getText().toString().trim();

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty() || prepTimeText.isEmpty()) {
            Toast.makeText(this, "יש למלא את כל השדות", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceText);
        int prepTime = Integer.parseInt(prepTimeText);

        FoodItem item = new FoodItem(name, category, price, prepTime, binding.cbAvailable.isChecked());
        foodItemsRef.push().setValue(item);
        finish();
    }
}
