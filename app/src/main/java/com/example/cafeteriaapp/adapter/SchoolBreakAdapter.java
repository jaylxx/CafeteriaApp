package com.example.cafeteriaapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.cafeteriaapp.R;
import com.example.cafeteriaapp.databinding.ItemSchoolBreakBinding;
import com.example.cafeteriaapp.model.SchoolBreak;

import java.util.ArrayList;

public class SchoolBreakAdapter extends ArrayAdapter<SchoolBreak> {

    private int orderPrep;
    private int now;

    public SchoolBreakAdapter(Context context, ArrayList<SchoolBreak> breaks, int orderPrep) {
        super(context, 0, breaks);
        this.orderPrep = orderPrep;
    }

    public void setNow(int now) {
        this.now = now;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ItemSchoolBreakBinding binding;
        if (convertView == null) {
            binding = ItemSchoolBreakBinding.inflate(LayoutInflater.from(getContext()), parent, false);
            convertView = binding.getRoot();
        } else {
            binding = ItemSchoolBreakBinding.bind(convertView);
        }

        SchoolBreak schoolBreak = getItem(position);
        int minutes = schoolBreak.getMinutesToEat(orderPrep, now);

        binding.tvBreak.setText("הפסקה " + schoolBreak.getNumber());
        binding.tvTime.setText(schoolBreak.getTimeText());
        binding.tvReady.setText("מוכן ב-" + SchoolBreak.formatTime(schoolBreak.getReadyTime(orderPrep, now)));
        binding.tvMinutes.setText(minutes + " דק' לאכול");

        if (schoolBreak.isOver(now)) {
            binding.tvBreak.setTextColor(getContext().getColor(R.color.gray));
            binding.tvTime.setTextColor(getContext().getColor(R.color.gray));
            binding.tvReady.setVisibility(View.GONE);
            binding.tvMinutes.setVisibility(View.GONE);
            setStatus(binding, "הסתיימה", R.drawable.chip_over, R.color.gray);
        } else {
            binding.tvBreak.setTextColor(getContext().getColor(R.color.black));
            binding.tvTime.setTextColor(getContext().getColor(R.color.orange));
            binding.tvReady.setVisibility(View.VISIBLE);
            binding.tvMinutes.setVisibility(View.VISIBLE);
            if (minutes >= 10) {
                setStatus(binding, "תספיק לאכול", R.drawable.chip_available, R.color.green);
            } else if (minutes >= 5) {
                setStatus(binding, "בקושי תספיק", R.drawable.chip_barely, R.color.orange);
            } else {
                setStatus(binding, "לא תספיק", R.drawable.chip_unavailable, R.color.red);
            }
        }

        return convertView;
    }

    private void setStatus(ItemSchoolBreakBinding binding, String text, int background, int color) {
        binding.tvStatus.setText(text);
        binding.tvStatus.setBackgroundResource(background);
        binding.tvStatus.setTextColor(getContext().getColor(color));
    }
}
