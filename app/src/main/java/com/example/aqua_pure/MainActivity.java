package com.example.aqua_pure;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.aqua_pure.ui.home.HomeFragment;
import com.example.aqua_pure.ui.sensor.SensorFragment;
import com.example.aqua_pure.ui.water.WaterFragment;
import com.example.aqua_pure.ui.history.HistoryFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        loadFragment(new HomeFragment());

        findViewById(R.id.btnHome).setOnClickListener(v -> loadFragment(new HomeFragment()));
        findViewById(R.id.btnSensor).setOnClickListener(v -> loadFragment(new SensorFragment()));
        findViewById(R.id.btnWater).setOnClickListener(v -> loadFragment(new WaterFragment()));
        findViewById(R.id.btnHistory).setOnClickListener(v -> loadFragment(new HistoryFragment()));
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }
}