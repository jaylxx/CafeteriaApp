package com.example.cafeteriaapp;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.adapter.OrderAdapter;
import com.example.cafeteriaapp.databinding.ActivityKitchenBinding;
import com.example.cafeteriaapp.model.Order;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

public class KitchenActivity extends AppCompatActivity {

    ActivityKitchenBinding binding;
    private ArrayList<Order> orders;
    private OrderAdapter adapter;
    private DatabaseReference usersRef;
    private ValueEventListener usersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKitchenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        orders = new ArrayList<>();
        adapter = new OrderAdapter(this, orders);
        binding.lvOrders.setAdapter(adapter);

        binding.lvOrders.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                showStatusDialog(orders.get(position));
            }
        });

        usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                updateOrders(snapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(KitchenActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        usersRef.addValueEventListener(usersListener);
    }

    private void updateOrders(DataSnapshot snapshot) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        orders.clear();
        for (DataSnapshot user : snapshot.getChildren()) {
            for (DataSnapshot child : user.child("orders").getChildren()) {
                Order order = child.getValue(Order.class);
                if (order != null && today.equals(order.getDate()) && !"נאספה".equals(order.getStatus())) {
                    order.setKey(child.getKey());
                    order.setUserId(user.getKey());
                    orders.add(order);
                }
            }
        }
        Collections.sort(orders, new Comparator<Order>() {
            @Override
            public int compare(Order a, Order b) {
                return Integer.compare(a.getBreakNumber(), b.getBreakNumber());
            }
        });
        adapter.notifyDataSetChanged();

        if (orders.isEmpty()) {
            binding.tvEmpty.setVisibility(View.VISIBLE);
            binding.lvOrders.setVisibility(View.GONE);
        } else {
            binding.tvEmpty.setVisibility(View.GONE);
            binding.lvOrders.setVisibility(View.VISIBLE);
        }
    }

    private String getNextStatus(String status) {
        if ("התקבלה".equals(status)) {
            return "בהכנה";
        } else if ("בהכנה".equals(status)) {
            return "מוכנה";
        } else {
            return "נאספה";
        }
    }

    private void showStatusDialog(final Order order) {
        final String nextStatus = getNextStatus(order.getStatus());
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("עדכון הזמנה");
        builder.setMessage("ההזמנה של " + order.getCustomerName() + "\nלשנות את הסטטוס ל\"" + nextStatus + "\"?");
        builder.setPositiveButton("כן", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                updateStatus(order, nextStatus);
            }
        });
        builder.setNegativeButton("לא", null);
        builder.show();
    }

    private void updateStatus(Order order, String status) {
        usersRef.child(order.getUserId()).child("orders").child(order.getKey()).child("status").setValue(status).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (!task.isSuccessful()) {
                    Toast.makeText(KitchenActivity.this, task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        usersRef.removeEventListener(usersListener);
    }
}
