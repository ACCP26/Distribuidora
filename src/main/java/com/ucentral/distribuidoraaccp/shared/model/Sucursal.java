package com.ucentral.distribuidoraaccp.shared.model;

public class Sucursal {
    private String id;
    private String nombre;
    private String ubicacion;
    private String routingKey;

    // Constructor vacío
    public Sucursal() {
    }

    // Constructor con parámetros
    public Sucursal(String id, String nombre, String ubicacion, String routingKey) {
        this.id = id;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.routingKey = routingKey;
    }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getRoutingKey() {
        return routingKey;
    }

    public void setRoutingKey(String routingKey) {
        this.routingKey = routingKey;
    }

    @Override
    public String toString() {
        return "Sucursal{" +
                "id='" + id + '\'' +
                ", nombre='" + nombre + '\'' +
                ", ubicacion='" + ubicacion + '\'' +
                ", routingKey='" + routingKey + '\'' +
                '}';
    }
}