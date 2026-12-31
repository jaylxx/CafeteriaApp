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
    private SchoolBreak recommended;

    public SchoolBreakAdapter(Context context, ArrayList<SchoolBreak> breaks, int orderPrep) {
        super(context, 0, breaks);
        this.orderPrep = orderPrep;
    }

    public void setNow(int now) {
        this.now = now;
    }

    public void setRecommended(SchoolBreak recommended) {
        this.recommended = recommended;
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

        float density = getContext().getResources().getDisplayMetrics().density;
        if (schoolBreak == recommended) {
            binding.cardBreak.setStrokeWidth(Math.round(2 * density));
            binding.cardBreak.setStrokeColor(getContext().getColor(R.color.orange));
            binding.cardBreak.setCardBackgroundColor(getContext().getColor(R.color.orange_light));
            binding.tvRecommended.setVisibility(View.VISIBLE);
        } else {
            binding.cardBreak.setStrokeWidth(Math.round(density));
            binding.cardBreak.setStrokeColor(getContext().getColor(R.color.border));
            binding.cardBreak.setCardBackgroundColor(getContext().getColor(R.color.white));
            binding.tvRecommended.setVisibility(View.GONE);
        }

        if (schoolBreak.isOver(now)) {
            binding.cardBreak.setAlpha(0.5f);
            binding.tvBreak.setTextColor(getContext().getColor(R.color.gray));
            binding.tvTime.setTextColor(getContext().getColor(R.color.gray));
            binding.tvReady.setVisibility(View.GONE);
            binding.tvMinutes.setVisibility(View.GONE);
            setStatus(binding, "הסתיימה", R.drawable.chip_over, R.color.gray);
        } else {
            binding.cardBreak.setAlpha(1f);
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
