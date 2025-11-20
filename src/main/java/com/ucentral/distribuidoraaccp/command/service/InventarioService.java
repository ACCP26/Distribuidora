package com.ucentral.distribuidoraaccp.command.service;

import com.ucentral.distribuidoraaccp.shared.model.Inventario;
import com.ucentral.distribuidoraaccp.shared.model.Pedido;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InventarioService {

    private Map<String, Inventario> inventarios = new ConcurrentHashMap<>();

    public InventarioService() {
        // Inicializar inventarios de ejemplo
        inventarios.put("Laptop", new Inventario("Laptop", 10));
        inventarios.put("Mouse", new Inventario("Mouse", 50));
        inventarios.put("Teclado", new Inventario("Teclado", 30));
        inventarios.put("Monitor", new Inventario("Monitor", 15));
        inventarios.put("Libro Java", new Inventario("Libro Java", 20));
        inventarios.put("Libro Spring", new Inventario("Libro Spring", 25));
    }

    // Procesar pedido y retornar resultado
    public ResultadoPedido procesarPedido(Pedido pedido) {
        String producto = pedido.getProducto();
        int cantidad = pedido.getCantidad();

        Inventario inventario = inventarios.get(producto);

        if (inventario == null) {
            return new ResultadoPedido(false, "❌ Producto no existe en inventario: " + producto, 0);
        }

        boolean exito = inventario.reservarStock(cantidad);
        int stockRestante = inventario.getStock();

        if (exito) {
            return new ResultadoPedido(true,
                    "✅ Pedido APROBADO - " + cantidad + " " + producto +
                            " enviados a " + pedido.getSucursalDestino() +
                            " | Stock restante: " + stockRestante,
                    stockRestante);
        } else {
            return new ResultadoPedido(false,
                    "❌ Pedido RECHAZADO - Stock insuficiente: " + producto +
                            " | Solicitado: " + cantidad + " | Disponible: " + stockRestante,
                    stockRestante);
        }
    }

    // Obtener stock actual
    public int getStock(String producto) {
        Inventario inventario = inventarios.get(producto);
        return inventario != null ? inventario.getStock() : 0;
    }

    // Obtener todos los inventarios
    public Map<String, Inventario> getInventarios() {
        return new ConcurrentHashMap<>(inventarios);
    }

    // Clase para resultado del pedido
    public static class ResultadoPedido {
        private boolean aprobado;
        private String mensaje;
        private int stockRestante;

        public ResultadoPedido(boolean aprobado, String mensaje, int stockRestante) {
            this.aprobado = aprobado;
            this.mensaje = mensaje;
            this.stockRestante = stockRestante;
        }

        // Getters
        public boolean isAprobado() { return aprobado; }
        public String getMensaje() { return mensaje; }
        public int getStockRestante() { return stockRestante; }
    }
}