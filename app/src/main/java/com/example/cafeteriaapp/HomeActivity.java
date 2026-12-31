package com.example.cafeteriaapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.adapter.OrderAdapter;
import com.example.cafeteriaapp.databinding.ActivityHomeBinding;
import com.example.cafeteriaapp.model.Cart;
import com.example.cafeteriaapp.model.Order;
import com.example.cafeteriaapp.model.SchoolBreak;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    ActivityHomeBinding binding;
    private DatabaseReference ordersRef;
    private ValueEventListener ordersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        binding.tvGreeting.setText("שלום, " + email.split("@")[0]);

        binding.btnFoodDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, FoodItemListActivity.class);
                startActivity(intent);
            }
        });

        binding.btnCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, CartActivity.class);
                startActivity(intent);
            }
        });

        binding.btnKitchen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, KitchenActivity.class);
                startActivity(intent);
            }
        });

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseDatabase.getInstance().getReference("workers").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (Boolean.TRUE.equals(snapshot.getValue())) {
                    binding.btnKitchen.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        ordersRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("orders");
        ordersListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                updateOrder(snapshot);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(HomeActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
    }

    @Override
    protected void onStart() {
        super.onStart();
        ordersRef.addValueEventListener(ordersListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        ordersRef.removeEventListener(ordersListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBreak();
        updateCartCount();
    }

    private void updateBreak() {
        Calendar calendar = Calendar.getInstance();
        int now = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);

        for (SchoolBreak schoolBreak : SchoolBreak.getAll()) {
            if (!schoolBreak.isOver(now)) {
                binding.tvBreakTime.setVisibility(View.VISIBLE);
                binding.tvBreakLeft.setVisibility(View.VISIBLE);
                binding.tvBreakTime.setText(schoolBreak.getTimeText());
                if (now >= schoolBreak.getStart()) {
                    binding.tvBreakTitle.setText("הפסקה עכשיו");
                    binding.tvBreakLeft.setText("נשארו " + (schoolBreak.getEnd() - now) + " דק'");
                } else {
                    binding.tvBreakTitle.setText("ההפסקה הבאה");
                    binding.tvBreakLeft.setText("מתחילה בעוד " + (schoolBreak.getStart() - now) + " דק'");
                }
                return;
            }
        }

        binding.tvBreakTitle.setText("אין עוד הפסקות היום");
        binding.tvBreakTime.setVisibility(View.GONE);
        binding.tvBreakLeft.setVisibility(View.GONE);
    }

    private void updateOrder(DataSnapshot snapshot) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        Order newest = null;
        for (DataSnapshot child : snapshot.getChildren()) {
            Order order = child.getValue(Order.class);
            if (order != null && today.equals(order.getDate()) && !"נאספה".equals(order.getStatus())) {
                newest = order;
            }
        }

        if (newest == null) {
            binding.cardOrder.setVisibility(View.GONE);
        } else {
            binding.cardOrder.setVisibility(View.VISIBLE);
            binding.tvOrderTime.setText(newest.getBreakTime());
            binding.tvOrderItems.setText(newest.getItemsText());
            OrderAdapter.showStatus(binding.tvOrderStatus, newest.getStatus());
        }
    }

    private void updateCartCount() {
        if (Cart.getCount() == 0) {
            binding.tvCartCount.setText("ריקה");
        } else {
            binding.tvCartCount.setText(Cart.getCount() + " מנות");
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_about) {
            showAboutDialog();
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            Cart.clear();
            ordersRef.removeEventListener(ordersListener);
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(HomeActivity.this, SignInActivity.class);
            startActivity(intent);
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_exit) {
            showExitDialog();
            return true;
        } else if (item.getItemId() == R.id.action_cart) {
            Intent intent = new Intent(HomeActivity.this, CartActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("אודות");
        builder.setMessage("הקפיטריה – הזמנת אוכל להפסקה בלי לעמוד בתור.\nפותח על ידי ארטמי פריאדקו");
        builder.setPositiveButton("סגור", null);
        builder.show();
    }

    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("יציאה");
        builder.setMessage("לצאת מהאפליקציה?");
        builder.setPositiveButton("כן", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });
        builder.setNegativeButton("לא", null);
        builder.show();
    }
}
