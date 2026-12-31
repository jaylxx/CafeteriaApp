package com.example.cafeteriaapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cafeteriaapp.adapter.SchoolBreakAdapter;
import com.example.cafeteriaapp.databinding.ActivityChooseBreakBinding;
import com.example.cafeteriaapp.model.Cart;
import com.example.cafeteriaapp.model.SchoolBreak;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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
        adapter.setNow(now);
        adapter.notifyDataSetChanged();
        binding.tvRecommended.setText(getRecommendedText());
    }

    private String getRecommendedText() {
        boolean allOver = true;
        for (SchoolBreak schoolBreak : breaks) {
            if (!schoolBreak.isOver(now)) {
                allOver = false;
                if (schoolBreak.getMinutesToEat(Cart.getPrepTime(), now) >= 10) {
                    return "מומלץ: \u200E" + schoolBreak.getTimeText();
                }
            }
        }
        if (allOver) {
            return "אין עוד הפסקות היום";
        }
        return "אין הפסקה מומלצת";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        loadsRef.removeEventListener(loadsListener);
    }
}
