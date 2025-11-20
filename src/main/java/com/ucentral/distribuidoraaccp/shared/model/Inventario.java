package com.ucentral.distribuidoraaccp.shared.model;

import java.util.concurrent.atomic.AtomicInteger;

public class Inventario {
    private String producto;
    private AtomicInteger stock; // Usamos AtomicInteger para thread-safety

    public Inventario(String producto, int stockInicial) {
        this.producto = producto;
        this.stock = new AtomicInteger(stockInicial);
    }

    // Intentar reservar stock, retorna true si fue exitoso
    public boolean reservarStock(int cantidad) {
        int stockActual;
        int nuevoStock;

        do {
            stockActual = stock.get();
            if (stockActual < cantidad) {
                return false; // No hay suficiente stock
            }
            nuevoStock = stockActual - cantidad;
        } while (!stock.compareAndSet(stockActual, nuevoStock));

        return true;
    }

    // Getters
    public String getProducto() {
        return producto;
    }

    public int getStock() {
        return stock.get();
    }

    @Override
    public String toString() {
        return "Inventario{producto='" + producto + "', stock=" + stock + "}";
    }
}