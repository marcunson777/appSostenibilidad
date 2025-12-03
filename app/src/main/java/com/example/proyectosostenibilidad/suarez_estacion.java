package com.example.proyectosostenibilidad;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class suarez_estacion extends AppCompatActivity {

    private List<Sensor> zafraSensors;
    private SensorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suarez_estacion);

        // Edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // BottomNavigationView
        BottomNavigationView bottomNav = findViewById(R.id.navHarninaPantalla);
        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.volver) {
                finish();
                return true;
            }
            return false;
        });

        // RecyclerView
        RecyclerView recyclerView = findViewById(R.id.sensorRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Lista de sensores de Zafra
        zafraSensors = new ArrayList<>();
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_solar_radiation", "Radiación solar"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_feels_like_temperature", "Temperatura actual"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_humidity", "Humedad relativa (%)"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_absolute_pressure", "Presión atmosférica (hPa)"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_wind_speed", "Velocidad del viento"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_wind_direction", "Dirección del viento"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_hourly_rain_rate", "Precipitación actual"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_daily_rain_rate", "Precipitación diaria"));
        zafraSensors.add(new Sensor("sensor.hp1000se_pro_pro_v1_9_0_yearly_rain_rate", "Precipitación anual"));

        // Adapter
        adapter = new SensorAdapter(zafraSensors);
        recyclerView.setAdapter(adapter);

        // Cargar valores desde Home Assistant
        cargarDatosSensores();
    }

    private void cargarDatosSensores() {
        for (Sensor sensor : zafraSensors) {
            HomeAssistantApiEstacion.getSensorState(sensor.getEntityId(), new HomeAssistantApiEstacion.SensorCallback() {
                @Override
                public void onSuccess(JSONObject json) {
                    String state = json.optString("state", "?");
                    String unit = "";
                    JSONObject attributes = json.optJSONObject("attributes");
                    if (attributes != null) {
                        unit = attributes.optString("unit_of_measurement", "");
                    }

                    sensor.setState(state);
                    sensor.setUnit(unit);

                    runOnUiThread(() -> adapter.notifyDataSetChanged());
                }

                @Override
                public void onError(IOException e, int code) {
                    sensor.setState("Error");
                    sensor.setUnit("");
                    runOnUiThread(() -> adapter.notifyDataSetChanged());
                }
            });
        }
    }
}
