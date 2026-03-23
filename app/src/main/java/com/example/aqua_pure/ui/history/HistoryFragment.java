package com.example.aqua_pure.ui.history;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.aqua_pure.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class HistoryFragment extends Fragment {

    private TextView tvWeekRange;
    private BarChart waterChart;
    private LineChart sensorChart;

    private SharedPreferences prefs;

    private static final String PREF_NAME = "AquaPurePrefs";
    private final String[] weekLabels = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    public HistoryFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvWeekRange = view.findViewById(R.id.tvWeekRange);
        waterChart = view.findViewById(R.id.waterChart);
        sensorChart = view.findViewById(R.id.sensorChart);

        prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        showWeekRange();
        loadWeeklyWaterChart();
        loadWeeklySensorChart();
        clearOldMonthlySensorData();
    }

    @Override
    public void onResume() {
        super.onResume();
        showWeekRange();
        loadWeeklyWaterChart();
        loadWeeklySensorChart();
    }

    private Calendar getIndiaCalendar() {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"));
    }

    private String formatDate(Calendar calendar) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy_M_d", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        return sdf.format(calendar.getTime());
    }

    private Calendar getWeekMonday() {
        Calendar cal = getIndiaCalendar();
        cal.setFirstDayOfWeek(Calendar.MONDAY);

        int currentDay = cal.get(Calendar.DAY_OF_WEEK);
        int diff;

        if (currentDay == Calendar.SUNDAY) {
            diff = -6;
        } else {
            diff = Calendar.MONDAY - currentDay;
        }

        cal.add(Calendar.DAY_OF_MONTH, diff);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        return cal;
    }

    private void showWeekRange() {
        Calendar start = getWeekMonday();
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.DAY_OF_MONTH, 6);

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));

        String range = sdf.format(start.getTime()) + " - " + sdf.format(end.getTime());
        tvWeekRange.setText("Week: " + range);
    }

    private void loadWeeklyWaterChart() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        Calendar monday = getWeekMonday();

        int maxWater = 0;

        for (int i = 0; i < 7; i++) {
            Calendar day = (Calendar) monday.clone();
            day.add(Calendar.DAY_OF_MONTH, i);

            String dateKey = formatDate(day);
            int waterValue = prefs.getInt("water_" + dateKey, 0);

            Log.d("WATER_HISTORY", "water_" + dateKey + " = " + waterValue);

            if (waterValue > maxWater) {
                maxWater = waterValue;
            }

            entries.add(new BarEntry(i, waterValue));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Water Intake");
        dataSet.setColor(Color.rgb(0, 191, 255));
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(11f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.55f);

        waterChart.setData(barData);
        waterChart.setFitBars(true);
        waterChart.setDrawGridBackground(false);
        waterChart.setDrawBarShadow(false);
        waterChart.setPinchZoom(false);
        waterChart.setScaleEnabled(false);
        waterChart.animateY(800);

        Description description = new Description();
        description.setText("");
        waterChart.setDescription(description);

        XAxis xAxis = waterChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, true);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(weekLabels));
        xAxis.setDrawGridLines(false);
        xAxis.setTextSize(12f);
        xAxis.setTextColor(Color.BLACK);
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(6.5f);

        YAxis leftAxis = waterChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);

        float axisMax;
        if (maxWater <= 1000) {
            axisMax = 1000f;
        } else if (maxWater <= 2000) {
            axisMax = 2000f;
        } else if (maxWater <= 3000) {
            axisMax = 3000f;
        } else if (maxWater <= 4000) {
            axisMax = 4000f;
        } else {
            axisMax = ((maxWater / 1000) + 1) * 1000f;
        }

        leftAxis.setAxisMaximum(axisMax);
        leftAxis.setGranularity(500f);
        leftAxis.setLabelCount((int) (axisMax / 500f) + 1, true);
        leftAxis.setTextSize(11f);
        leftAxis.setTextColor(Color.BLACK);
        leftAxis.setGridColor(Color.LTGRAY);
        leftAxis.setGridLineWidth(0.8f);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 1000f) {
                    float litres = value / 1000f;
                    if (litres == (int) litres) {
                        return (int) litres + " L";
                    } else {
                        return String.format(Locale.getDefault(), "%.1f L", litres);
                    }
                } else {
                    return (int) value + " ml";
                }
            }
        });

        YAxis rightAxis = waterChart.getAxisRight();
        rightAxis.setEnabled(false);

        Legend legend = waterChart.getLegend();
        legend.setEnabled(true);
        legend.setTextSize(12f);

        waterChart.invalidate();
    }

    private void loadWeeklySensorChart() {
        ArrayList<Entry> tdsEntries = new ArrayList<>();
        ArrayList<Entry> fluorideEntries = new ArrayList<>();

        Calendar monday = getWeekMonday();

        float maxSensor = 0f;

        for (int i = 0; i < 7; i++) {
            Calendar day = (Calendar) monday.clone();
            day.add(Calendar.DAY_OF_MONTH, i);

            String dateKey = formatDate(day);

            float tdsValue = prefs.getFloat("tds_" + dateKey, 0f);
            float fluorideValue = prefs.getFloat("fluoride_" + dateKey, 0f);

            Log.d("SENSOR_HISTORY", "tds_" + dateKey + " = " + tdsValue);
            Log.d("SENSOR_HISTORY", "fluoride_" + dateKey + " = " + fluorideValue);

            if (tdsValue > maxSensor) {
                maxSensor = tdsValue;
            }
            if (fluorideValue > maxSensor) {
                maxSensor = fluorideValue;
            }

            tdsEntries.add(new Entry(i, tdsValue));
            fluorideEntries.add(new Entry(i, fluorideValue));
        }

        LineDataSet tdsDataSet = new LineDataSet(tdsEntries, "TDS");
        tdsDataSet.setColor(Color.rgb(0, 102, 255));
        tdsDataSet.setCircleColor(Color.rgb(0, 102, 255));
        tdsDataSet.setLineWidth(3.5f);
        tdsDataSet.setCircleRadius(4.5f);
        tdsDataSet.setValueTextColor(Color.BLACK);
        tdsDataSet.setValueTextSize(10f);
        tdsDataSet.setDrawValues(true);

        LineDataSet fluorideDataSet = new LineDataSet(fluorideEntries, "Fluoride");
        fluorideDataSet.setColor(Color.rgb(255, 64, 129));
        fluorideDataSet.setCircleColor(Color.rgb(255, 64, 129));
        fluorideDataSet.setLineWidth(3.5f);
        fluorideDataSet.setCircleRadius(4.5f);
        fluorideDataSet.setValueTextColor(Color.BLACK);
        fluorideDataSet.setValueTextSize(10f);
        fluorideDataSet.setDrawValues(true);

        LineData lineData = new LineData(tdsDataSet, fluorideDataSet);
        sensorChart.setData(lineData);
        sensorChart.setDrawGridBackground(false);
        sensorChart.setPinchZoom(false);
        sensorChart.setScaleEnabled(false);
        sensorChart.animateY(800);

        Description description = new Description();
        description.setText("");
        sensorChart.setDescription(description);

        XAxis xAxis = sensorChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7, true);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(weekLabels));
        xAxis.setDrawGridLines(false);
        xAxis.setTextSize(12f);
        xAxis.setTextColor(Color.BLACK);
        xAxis.setAxisMinimum(-0.2f);
        xAxis.setAxisMaximum(6.2f);

        YAxis leftAxis = sensorChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(maxSensor <= 10f ? 10f : maxSensor + 50f);
        leftAxis.setTextSize(11f);
        leftAxis.setTextColor(Color.BLACK);
        leftAxis.setGridColor(Color.LTGRAY);
        leftAxis.setGridLineWidth(0.8f);

        YAxis rightAxis = sensorChart.getAxisRight();
        rightAxis.setEnabled(false);

        Legend legend = sensorChart.getLegend();
        legend.setEnabled(true);
        legend.setTextSize(12f);
        legend.setForm(Legend.LegendForm.LINE);

        sensorChart.invalidate();
    }

    private void clearOldMonthlySensorData() {
        SharedPreferences.Editor editor = prefs.edit();

        Calendar now = getIndiaCalendar();
        int currentMonth = now.get(Calendar.MONTH) + 1;
        int currentYear = now.get(Calendar.YEAR);

        Map<String, ?> allEntries = prefs.getAll();

        for (String key : allEntries.keySet()) {
            if (key.startsWith("tds_") || key.startsWith("fluoride_")) {
                try {
                    String datePart;
                    if (key.startsWith("tds_")) {
                        datePart = key.substring(4);
                    } else {
                        datePart = key.substring(9);
                    }

                    String[] parts = datePart.split("_");
                    int year = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]);

                    if (year != currentYear || month != currentMonth) {
                        editor.remove(key);
                    }
                } catch (Exception e) {
                    editor.remove(key);
                }
            }
        }

        editor.apply();
    }
}