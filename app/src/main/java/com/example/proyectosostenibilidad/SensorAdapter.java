package com.example.proyectosostenibilidad;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SensorAdapter extends RecyclerView.Adapter<SensorAdapter.SensorViewHolder> {

    private final List<Sensor> sensorList;

    public SensorAdapter(List<Sensor> sensorList) {
        this.sensorList = sensorList;
    }

    @NonNull
    @Override
    public SensorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.sensorlistado, parent, false);
        return new SensorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SensorViewHolder holder, int position) {
        Sensor sensor = sensorList.get(position);
        holder.name.setText(sensor.getName());
        holder.value.setText(sensor.getState() + " " + sensor.getUnit());

        // Cambiar icono según el tipo de sensor
        int iconRes = R.drawable.huerto; // icono por defecto
        String lowerName = sensor.getName().toLowerCase();

        if (lowerName.contains("temperatura") || lowerName.contains("sensación térmica")) {
            iconRes = R.drawable.temperatura;
        } else if (lowerName.contains("humedad")) {
            iconRes = R.drawable.humedad;
        } else if (lowerName.contains("presión")) {
            iconRes = R.drawable.presion;
        } else if (lowerName.contains("luminosidad") || lowerName.contains("radiación") || lowerName.contains("uvi") || lowerName.contains("sol")) {
            iconRes = R.drawable.luminosidad;
        } else if (lowerName.contains("viento")) {
            iconRes = R.drawable.viento;
        } else if (lowerName.contains("precipitación") || lowerName.contains("lluvia")) {
            iconRes = R.drawable.lluvia;
        }

        holder.icon.setImageResource(iconRes);
    }

    @Override
    public int getItemCount() {
        return sensorList.size();
    }

    public static class SensorViewHolder extends RecyclerView.ViewHolder {
        TextView name, value;
        ImageView icon;

        public SensorViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.sensorName);
            value = itemView.findViewById(R.id.sensorValue);
            icon = itemView.findViewById(R.id.sensorIcon);
        }
    }
}
