package com.example.proyectosostenibilidad;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class suarezFigueroa extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SensorAdapter adapter;
    private List<Sensor> sensorList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suarez_figueroa);

        recyclerView = findViewById(R.id.sensorRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        sensorList = new ArrayList<>();

        //sensores clase figueroa


        sensorList.add(new Sensor("sensor.agsex_sdf_pasillo_lht52_temperatura", "Temperatura (Aula)"));
        sensorList.add(new Sensor("sensor.agsex_sdf_pasillo_lht52_humedad", "Humedad (Aula)"));

        //sensores invernadero figueroa
        sensorList.add(new Sensor("", "Presión Atmosférica Invernadero"));
        sensorList.add(new Sensor("sensor.agsex_sdf_huerto_lht65n_temperatura", "Temperatura Invernadero"));
        sensorList.add(new Sensor("sensor.agsex_sdf_huerto_lht65n_humedad", "Humedad Invernadero"));
        sensorList.add(new Sensor("sensor.agsex_sdf_huerto_lht65n_iluminacionexterno", "Luminosidad Invernadero"));
        sensorList.add(new Sensor("sensor.agsex_sdf_invernadero_lht65n_temperatura", "Temperatura Tierra"));
        sensorList.add(new Sensor("sensor.agsex_sdf_invernadero_lht65n_humedad", "Humedad Tierra"));

        adapter = new SensorAdapter(sensorList);
        recyclerView.setAdapter(adapter);

        cargarDatosSensores();

        BottomNavigationView bottomNav = findViewById(R.id.navHarninaPantalla);
        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.volver) {
                finish();
                return true;

            } else if (id == R.id.sobreNosotros) {
                startActivity(new Intent(this, suarez_info.class));
                return true;
            } else if (id == R.id.estacion){
            startActivity(new Intent(this, suarez_estacion.class));
            }

            return false;
        });
    }

    private void cargarDatosSensores() {
        for (Sensor sensor : sensorList) {
            HomeAssistantApi.getSensorState(sensor.getEntityId(), new HomeAssistantApi.SensorCallback() {

                @Override
                public void onSuccess(JSONObject json) {
                    String state = json.optString("state", "?");
                    String unit = "";

                    if (json.has("attributes")) {
                        unit = json.optJSONObject("attributes")
                                .optString("unit_of_measurement", "");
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
