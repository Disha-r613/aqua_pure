package com.example.aqua_pure.ui.sensor;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.aqua_pure.R;

import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class SensorFragment extends Fragment {

    private TextView tvTdsValue;
    private EditText etManualTds, etFluoride;
    private Button btnSaveSensorData;

    private SharedPreferences prefs;
    private static final String PREF_NAME = "AquaPurePrefs";

    public SensorFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sensor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTdsValue = view.findViewById(R.id.tvTdsValue);
        etManualTds = view.findViewById(R.id.etManualTds);
        etFluoride = view.findViewById(R.id.etFluoride);
        btnSaveSensorData = view.findViewById(R.id.btnSaveSensorData);

        prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        loadTodaySensorValues();

        btnSaveSensorData.setOnClickListener(v -> saveSensorData());
    }

    private void saveSensorData() {
        String tdsInput = etManualTds.getText().toString().trim();
        String fluorideInput = etFluoride.getText().toString().trim();

        if (TextUtils.isEmpty(tdsInput) || TextUtils.isEmpty(fluorideInput)) {
            Toast.makeText(getContext(), "Enter both TDS and fluoride values", Toast.LENGTH_SHORT).show();
            return;
        }

        float tdsValue;
        float fluorideValue;

        try {
            tdsValue = Float.parseFloat(tdsInput);
            fluorideValue = Float.parseFloat(fluorideInput);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Enter valid numeric values", Toast.LENGTH_SHORT).show();
            return;
        }

        String todayDateKey = getTodayDateKey();

        prefs.edit()
                .putFloat("tds_" + todayDateKey, tdsValue)
                .putFloat("fluoride_" + todayDateKey, fluorideValue)
                .apply();

        tvTdsValue.setText(String.format(Locale.getDefault(), "Today's TDS: %.1f ppm", tdsValue));
        etManualTds.setText("");
        etFluoride.setText("");

        Toast.makeText(getContext(), "Sensor data saved", Toast.LENGTH_SHORT).show();
    }

    private void loadTodaySensorValues() {
        String todayDateKey = getTodayDateKey();

        float savedTds = prefs.getFloat("tds_" + todayDateKey, -1f);

        if (savedTds >= 0) {
            tvTdsValue.setText(String.format(Locale.getDefault(), "Today's TDS: %.1f ppm", savedTds));
        } else {
            tvTdsValue.setText("Today's TDS: No data");
        }
    }

    private String getTodayDateKey() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        return year + "_" + month + "_" + day;
    }
}