package com.example.cafeteriaapp;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.adapter.SchoolBreakAdapter;
import com.example.cafeteriaapp.databinding.ActivityChooseBreakBinding;
import com.example.cafeteriaapp.model.Cart;
import com.example.cafeteriaapp.model.Order;
import com.example.cafeteriaapp.model.SchoolBreak;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class ChooseBreakActivity extends AppCompatActivity {

    ActivityChooseBreakBinding binding;
    private ArrayList<SchoolBreak> breaks;
    private SchoolBreakAdapter adapter;
    private DatabaseReference loadsRef;
    private ValueEventListener loadsListener;
    private String date;
    private int now;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChooseBreakBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        breaks = SchoolBreak.getAll();
        adapter = new SchoolBreakAdapter(this, breaks, Cart.getPrepTime());
        binding.lvBreaks.setAdapter(adapter);

        binding.lvBreaks.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                SchoolBreak schoolBreak = breaks.get(position);
                if (canOrder(schoolBreak)) {
                    showSendOrderDialog(schoolBreak);
                }
            }
        });

        date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        loadsRef = FirebaseDatabase.getInstance().getReference("breakLoads").child(date);
        loadsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (SchoolBreak schoolBreak : breaks) {
                    Integer load = snapshot.child(String.valueOf(schoolBreak.getNumber())).getValue(Integer.class);
                    if (load == null) {
                        schoolBreak.setLoad(0);
                    } else {
                        schoolBreak.setLoad(load);
                    }
                }
                updateBreaks();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChooseBreakActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };
        loadsRef.addValueEventListener(loadsListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBreaks();
    }

    private void updateBreaks() {
        Calendar calendar = Calendar.getInstance();
        now = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
        SchoolBreak recommended = getRecommended();
        adapter.setNow(now);
        adapter.setRecommended(recommended);
        adapter.notifyDataSetChanged();

        if (recommended != null) {
            binding.tvRecommended.setText("באיזו הפסקה לאסוף?");
        } else if (breaks.get(breaks.size() - 1).isOver(now)) {
            binding.tvRecommended.setText("אין עוד הפסקות היום");
        } else {
            binding.tvRecommended.setText("אין הפסקה מומלצת");
        }
    }

    private SchoolBreak getRecommended() {
        for (SchoolBreak schoolBreak : breaks) {
            if (!schoolBreak.isOver(now) && schoolBreak.getMinutesToEat(Cart.getPrepTime(), now) >= 10) {
                return schoolBreak;
            }
        }
        return null;
    }

    private boolean canOrder(SchoolBreak schoolBreak) {
        updateBreaks();
        if (Cart.getCount() == 0) {
            Toast.makeText(this, "העגלה ריקה", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (schoolBreak.isOver(now)) {
            Toast.makeText(this, "ההפסקה כבר הסתיימה", Toast.LENGTH_SHORT).show();
            return false;
        }
        int minutes = schoolBreak.getMinutesToEat(Cart.getPrepTime(), now);
        if (minutes < 5) {
            Toast.makeText(this, "לא תספיק לאכול, יישארו רק " + minutes + " דק'", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void showSendOrderDialog(final SchoolBreak schoolBreak) {
        String readyTime = SchoolBreak.formatTime(schoolBreak.getReadyTime(Cart.getPrepTime(), now));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("שליחת הזמנה");
        builder.setMessage("הפסקה " + schoolBreak.getNumber() + ": \u200E" + schoolBreak.getTimeText()
                + "\nמוכן ב-" + readyTime
                + "\nסה\"כ: " + getTotalText());
        builder.setPositiveButton("שלח", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (canOrder(schoolBreak)) {
                    sendOrder(schoolBreak);
                }
            }
        });
        builder.setNegativeButton("ביטול", null);
        builder.show();
    }

    private void sendOrder(SchoolBreak schoolBreak) {
        binding.lvBreaks.setEnabled(false);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference();
        String key = rootRef.child("users").child(uid).child("orders").push().getKey();
        Order order = new Order(key, date, schoolBreak.getNumber(), schoolBreak.getTimeText(),
                new ArrayList<>(Cart.getItems()), Cart.getTotal(), Cart.getPrepTime());
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        order.setCustomerName(email.split("@")[0]);
        order.setUserId(uid);

        HashMap<String, Object> updates = new HashMap<>();
        updates.put("users/" + uid + "/orders/" + key, order);
        updates.put("breakLoads/" + date + "/" + schoolBreak.getNumber(), ServerValue.increment(Cart.getPrepTime()));

        rootRef.updateChildren(updates).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Cart.clear();
                    Toast.makeText(ChooseBreakActivity.this, "ההזמנה נשלחה", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    binding.lvBreaks.setEnabled(true);
                    Toast.makeText(ChooseBreakActivity.this, task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private String getTotalText() {
        double total = Cart.getTotal();
        if (total == (int) total) {
            return (int) total + " ₪";
        } else {
            return String.format("%.2f ₪", total);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        loadsRef.removeEventListener(loadsListener);
    }
}
