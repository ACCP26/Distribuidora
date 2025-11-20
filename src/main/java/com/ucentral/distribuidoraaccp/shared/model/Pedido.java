package com.ucentral.distribuidoraaccp.shared.model;

import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

public class Pedido implements Serializable {  // IMPLEMENTAR Serializable
    private static final long serialVersionUID = 1L;

    private String id;
    private String sucursalOrigen;
    private String sucursalDestino;
    private String producto;
    private Integer cantidad;
    private Date fecha;
    private String tipo;

    // Constructor vacío
    public Pedido() {
        this.id = UUID.randomUUID().toString();
        this.fecha = new Date();
    }

    // Constructor con parámetros
    public Pedido(String sucursalOrigen, String sucursalDestino, String producto, Integer cantidad, String tipo) {
        this.id = UUID.randomUUID().toString();
        this.sucursalOrigen = sucursalOrigen;
        this.sucursalDestino = sucursalDestino;
        this.producto = producto;
        this.cantidad = cantidad;
        this.fecha = new Date();
        this.tipo = tipo;
    }

    // Getters y Setters (mantener los que ya tienes)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSucursalOrigen() {
        return sucursalOrigen;
    }

    public void setSucursalOrigen(String sucursalOrigen) {
        this.sucursalOrigen = sucursalOrigen;
    }

    public String getSucursalDestino() {
        return sucursalDestino;
    }

    public void setSucursalDestino(String sucursalDestino) {
        this.sucursalDestino = sucursalDestino;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "id='" + id + '\'' +
                ", sucursalOrigen='" + sucursalOrigen + '\'' +
                ", sucursalDestino='" + sucursalDestino + '\'' +
                ", producto='" + producto + '\'' +
                ", cantidad=" + cantidad +
                ", fecha=" + fecha +
                ", tipo='" + tipo + '\'' +
                '}';
    }
}