package com.example.cafeteriaapp;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.databinding.ActivityHomeBinding;
import com.example.cafeteriaapp.model.Cart;
import com.example.cafeteriaapp.model.SchoolBreak;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Calendar;

public class HomeActivity extends AppCompatActivity {

    ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        binding.tvGreeting.setText("שלום, " + email.split("@")[0]);

        binding.btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showClearDialog();
            }
        });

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
        if (item.getItemId() == R.id.action_settings) {
            binding.tvStatus.setText("בחרת: הגדרות");
            return true;
        } else if (item.getItemId() == R.id.action_about) {
            binding.tvStatus.setText("בחרת: אודות");
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            Cart.clear();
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

    private void showClearDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("ניקוי הודעה");
        builder.setMessage("לנקות את ההודעה שעל המסך?");
        builder.setPositiveButton("כן", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                binding.tvStatus.setText("");
            }
        });
        builder.setNegativeButton("לא", null);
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
