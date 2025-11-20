package com.ucentral.distribuidoraaccp.command.service;

import com.ucentral.distribuidoraaccp.shared.model.Pedido;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProcesadorPedidosService {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private RabbitMQSender rabbitMQSender;

    private final Object lock = new Object();

    // Procesar pedido de manera sincronizada (uno a la vez)
    public synchronized void procesarPedido(Pedido pedido) {
        System.out.println("🔄 PROCESANDO PEDIDO EN COLA: " + pedido.getProducto() +
                " x" + pedido.getCantidad() + " para " + pedido.getSucursalDestino() +
                " | Origen: " + pedido.getSucursalOrigen());

        try {
            // Simular procesamiento (1 segundo)
            Thread.sleep(1000);

            // Procesar el pedido en el inventario
            InventarioService.ResultadoPedido resultado = inventarioService.procesarPedido(pedido);

            // Enviar respuesta a la sucursal origen
            String routingKeyRespuesta = "respuesta." + pedido.getSucursalOrigen();
            String mensajeCompleto = resultado.getMensaje() + " | Pedido #" + pedido.getId().substring(0, 8);

            rabbitMQSender.enviarRespuestaInventario(mensajeCompleto, routingKeyRespuesta);

            // También enviar notificación si el pedido fue rechazado por stock agotado
            if (!resultado.isAprobado() && resultado.getStockRestante() == 0) {
                // Notificar a todas las sucursales que el producto se agotó
                String mensajeAgotado = "🚫 PRODUCTO AGOTADO: " + pedido.getProducto() +
                        " | Último pedido rechazado para " + pedido.getSucursalOrigen();
                rabbitMQSender.enviarAlertaTopic(mensajeAgotado, "producto.agotado.stock");
                System.out.println("🚫 ALERTA AGOTADO ENVIADA: " + mensajeAgotado);
            }

            System.out.println("✅ PEDIDO PROCESADO: " + resultado.getMensaje());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("❌ ERROR procesando pedido: " + e.getMessage());
        }
    }
}
