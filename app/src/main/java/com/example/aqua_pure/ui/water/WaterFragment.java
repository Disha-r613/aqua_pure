package com.example.aqua_pure.ui.water;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.aqua_pure.R;

import java.util.Calendar;
import java.util.TimeZone;

public class WaterFragment extends Fragment {

    private EditText etWaterInput;
    private Button btnAddWater;
    private TextView tvTodayWater, tvWaterQuote;
    private ProgressBar progressWater;

    private SharedPreferences prefs;

    private static final String PREF_NAME = "AquaPurePrefs";
    private static final String DAILY_GOAL_KEY = "daily_goal_ml";
    private static final int DEFAULT_DAILY_GOAL = 3000;

    private final String[] quotes = new String[]{
            "Keep going, every sip matters.",
            "Hydration is a step towards better health.",
            "Drink water, stay fresh.",
            "A healthy day starts with enough water.",
            "Small sips add up to a big difference."
    };

    public WaterFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_water, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etWaterInput = view.findViewById(R.id.etWaterInput);
        btnAddWater = view.findViewById(R.id.btnAddWater);
        tvTodayWater = view.findViewById(R.id.tvTodayWater);
        tvWaterQuote = view.findViewById(R.id.tvWaterQuote);
        progressWater = view.findViewById(R.id.progressWater);

        prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        int goal = prefs.getInt(DAILY_GOAL_KEY, DEFAULT_DAILY_GOAL);
        progressWater.setMax(goal);

        setDailyQuote();
        loadTodayWater();

        btnAddWater.setOnClickListener(v -> addWaterForToday());
    }

    private void addWaterForToday() {
        String input = etWaterInput.getText().toString().trim();

        if (TextUtils.isEmpty(input)) {
            Toast.makeText(getContext(), "Enter water amount in ml", Toast.LENGTH_SHORT).show();
            return;
        }

        int addedMl;
        try {
            addedMl = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (addedMl <= 0) {
            Toast.makeText(getContext(), "Water amount must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        String todayKey = getTodayWaterKey();
        int current = prefs.getInt(todayKey, 0);
        int updated = current + addedMl;

        prefs.edit().putInt(todayKey, updated).apply();

        etWaterInput.setText("");
        loadTodayWater();

        Toast.makeText(getContext(), "Water intake updated", Toast.LENGTH_SHORT).show();
    }

    private void loadTodayWater() {
        String todayKey = getTodayWaterKey();
        int todayWater = prefs.getInt(todayKey, 0);

        tvTodayWater.setText("Today's intake: " + todayWater + " ml");

        int goal = prefs.getInt(DAILY_GOAL_KEY, DEFAULT_DAILY_GOAL);
        progressWater.setMax(goal);
        progressWater.setProgress(Math.min(todayWater, goal));
    }

    private void setDailyQuote() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        int dayIndex = calendar.get(Calendar.DAY_OF_YEAR) % quotes.length;
        tvWaterQuote.setText(quotes[dayIndex]);
    }

    private String getTodayWaterKey() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        return "water_" + year + "_" + month + "_" + day;
    }
}