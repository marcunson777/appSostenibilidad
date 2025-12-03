package com.example.proyectosostenibilidad;

public class Sensor {
    private String entityId;
    private String name;
    private String state;
    private String unit;

    public Sensor(String entityId, String name) {
        this.entityId = entityId;
        this.name = name;
        this.state = "Cargando…";
        this.unit = "";
    }

    public String getEntityId() { return entityId; }
    public String getName() { return name; }
    public String getState() { return state; }
    public String getUnit() { return unit; }

    public void setState(String state) { this.state = state; }
    public void setUnit(String unit) { this.unit = unit; }
}
