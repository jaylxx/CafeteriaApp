package com.example.cafeteriaapp;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.adapter.FoodItemAdapter;
import com.example.cafeteriaapp.databinding.ActivityCartBinding;
import com.example.cafeteriaapp.model.Cart;
import com.example.cafeteriaapp.model.FoodItem;

public class CartActivity extends AppCompatActivity {

    ActivityCartBinding binding;
    FoodItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        adapter = new FoodItemAdapter(this, Cart.getItems());
        binding.lvCart.setAdapter(adapter);

        binding.lvCart.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                showRemoveDialog(position);
            }
        });

        binding.btnSendOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSendOrderDialog();
            }
        });

        updateCart();
    }

    private void updateCart() {
        adapter.notifyDataSetChanged();

        if (Cart.getCount() == 0) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.lvCart.setVisibility(View.GONE);
            binding.btnSendOrder.setEnabled(false);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.lvCart.setVisibility(View.VISIBLE);
            binding.btnSendOrder.setEnabled(true);
        }

        binding.tvTotal.setText("סה\"כ: " + getTotalText());
    }

    private String getTotalText() {
        double total = Cart.getTotal();
        if (total == (int) total) {
            return (int) total + " ₪";
        } else {
            return String.format("%.2f ₪", total);
        }
    }

    private void showRemoveDialog(final int position) {
        FoodItem item = Cart.getItems().get(position);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("הסרה מהעגלה");
        builder.setMessage("להסיר את " + item.getName() + " מהעגלה?");
        builder.setPositiveButton("כן", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Cart.remove(position);
                updateCart();
            }
        });
        builder.setNegativeButton("לא", null);
        builder.show();
    }

    private void showSendOrderDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("שליחת הזמנה");
        builder.setMessage("לשלוח הזמנה בסך " + getTotalText() + "?");
        builder.setPositiveButton("שלח", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Cart.clear();
                updateCart();
                Toast.makeText(CartActivity.this, "ההזמנה נשלחה! אפשר לאסוף בהפסקה", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("ביטול", null);
        builder.show();
    }
}
