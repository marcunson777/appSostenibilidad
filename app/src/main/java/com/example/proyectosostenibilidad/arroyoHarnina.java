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

// Renombramos la clase para reflejar que contiene datos de aula e invernadero
public class arroyoHarnina extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SensorAdapter adapter;
    private List<Sensor> sensorList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Asegúrate de usar el layout correcto
        setContentView(R.layout.activity_arroyo_harnina);

        recyclerView = findViewById(R.id.sensorRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 🧑‍🏫 SENSORES DEL AULA
        sensorList = new ArrayList<>();
        sensorList.add(new Sensor("sensor.nodered_85fc6704af4125bc", "Temperatura (Aula)"));
        sensorList.add(new Sensor("sensor.nodered_b9433cda6efee4ba", "Humedad (Aula)"));

        // 🌿 SENSORES DEL INVERNADERO
        // Los IDs que proporcionaste para el invernadero en el mensaje anterior:
        sensorList.add(new Sensor("sensor.nodered_401cd91308d88e24", "Temperatura Ambiente (Inv.)"));
        sensorList.add(new Sensor("sensor.nodered_bc5a1c3b0f79325b", "Humedad Ambiente (Inv.)"));
        sensorList.add(new Sensor("sensor.nodered_1e5a20d2b24a988a", "Presión Atmosférica (Inv.)"));
        sensorList.add(new Sensor("sensor.nodered_7542101674aa9aa0", "Luminosidad (Inv.)"));
        sensorList.add(new Sensor("sensor.sensor_temperatura_invernadero", "Temperatura de la Tierra (Inv.)"));
        sensorList.add(new Sensor("sensor.sensor_humedad_invernadero", "Humedad de la Tierra (Inv.)"));


        adapter = new SensorAdapter(sensorList);
        recyclerView.setAdapter(adapter);

        cargarDatosSensores();

        // Asumiendo que el ID del BottomNavigationView es navGeneralPantalla
        BottomNavigationView bottomNav = findViewById(R.id.navHarninaPantalla);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.volver) {
                finish();
                return true;
            } else if (id == R.id.sobreNosotros) {
                // Aquí podrías crear una clase de información general
                startActivity(new Intent(this, harnina_info.class));
                return true;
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
                        unit = json.optJSONObject("attributes").optString("unit_of_measurement", "");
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