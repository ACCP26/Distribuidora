package com.ucentral.distribuidoraaccp.service;

import jakarta.annotation.PostConstruct;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ucentral.distribuidoraaccp.model.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RabbitMQReceiver {

    @Autowired
    private SucursalService sucursalService;

    @Autowired
    private ProcesadorPedidosService procesadorPedidosService;

    private Map<String, List<Pedido>> pedidosDirect = new ConcurrentHashMap<>();
    private Map<String, List<String>> alertasTopic = new ConcurrentHashMap<>();
    private Map<String, List<String>> broadcastsFanout = new ConcurrentHashMap<>();
    private Map<String, List<String>> respuestasInventario = new ConcurrentHashMap<>();
    private Map<String, List<String>> alertasAgotado = new ConcurrentHashMap<>(); // SOLO alertas de agotado


    @PostConstruct
    public void init() {
        sucursalService.getTodasSucursales().forEach(sucursal -> {
            pedidosDirect.put(sucursal.getId(), new ArrayList<>());
            alertasTopic.put(sucursal.getId(), new ArrayList<>());
            broadcastsFanout.put(sucursal.getId(), new ArrayList<>());
            respuestasInventario.put(sucursal.getId(), new ArrayList<>());
            alertasAgotado.put(sucursal.getId(), new ArrayList<>());
        });
    }

    // === DIRECT EXCHANGE - Pedidos específicos (usar colas existentes) ===

    @RabbitListener(queues = "sucursal.central.pedidos")
    public void recibirPedidoCentral(Pedido pedido) {
        System.out.println("📦 PEDIDO RECIBIDO EN CENTRAL: " +
                pedido.getProducto() + " x" + pedido.getCantidad() +
                " de " + pedido.getSucursalOrigen() + " para " + pedido.getSucursalDestino());

        // Solo procesar inventario si el pedido es PARA la central
        if ("central".equals(pedido.getSucursalDestino())) {
            procesadorPedidosService.procesarPedido(pedido);
        }

        // Siempre almacenar para mostrar en la UI
        pedidosDirect.get("central").add(0, pedido);
    }

    @RabbitListener(queues = "sucursal.sucursal-A.pedidos")
    public void recibirPedidoSucursalA(Pedido pedido) {
        System.out.println("📦 PEDIDO RECIBIDO en SUCURSAL-A: " +
                pedido.getProducto() + " x" + pedido.getCantidad() +
                " de " + pedido.getSucursalOrigen());

        // Solo procesar inventario si el pedido es PARA sucursal-A
        if ("sucursal-A".equals(pedido.getSucursalDestino())) {
            procesadorPedidosService.procesarPedido(pedido);
        }

        pedidosDirect.get("sucursal-A").add(0, pedido);
    }

    @RabbitListener(queues = "sucursal.sucursal-B.pedidos")
    public void recibirPedidoSucursalB(Pedido pedido) {
        System.out.println("📦 PEDIDO RECIBIDO en SUCURSAL-B: " +
                pedido.getProducto() + " x" + pedido.getCantidad() +
                " de " + pedido.getSucursalOrigen());

        if ("sucursal-B".equals(pedido.getSucursalDestino())) {
            procesadorPedidosService.procesarPedido(pedido);
        }

        pedidosDirect.get("sucursal-B").add(0, pedido);
    }

    @RabbitListener(queues = "sucursal.sucursal-C.pedidos")
    public void recibirPedidoSucursalC(Pedido pedido) {
        System.out.println("📦 PEDIDO RECIBIDO en SUCURSAL-C: " +
                pedido.getProducto() + " x" + pedido.getCantidad() +
                " de " + pedido.getSucursalOrigen());

        if ("sucursal-C".equals(pedido.getSucursalDestino())) {
            procesadorPedidosService.procesarPedido(pedido);
        }

        pedidosDirect.get("sucursal-C").add(0, pedido);
    }

    // === TOPIC EXCHANGE - Electrónica (TODAS las sucursales) ===

    @RabbitListener(queues = "sucursal.central.electronica")
    public void recibirAlertaElectronicaCentral(String mensaje) {
        System.out.println("🔌 ALERTA ELECTRÓNICA (TOPIC) en CENTRAL: " + mensaje);
        alertasTopic.get("central").add(0, "🔌 " + mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-A.electronica")
    public void recibirAlertaElectronicaA(String mensaje) {
        System.out.println("🔌 ALERTA ELECTRÓNICA (TOPIC) en SUCURSAL-A: " + mensaje);
        alertasTopic.get("sucursal-A").add(0, "🔌 " + mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-B.electronica")
    public void recibirAlertaElectronicaB(String mensaje) {
        System.out.println("🔌 ALERTA ELECTRÓNICA (TOPIC) en SUCURSAL-B: " + mensaje);
        alertasTopic.get("sucursal-B").add(0, "🔌 " + mensaje);
    }


    // === TOPIC EXCHANGE - Libros (TODAS las sucursales tienen cola de libros) ===

    @RabbitListener(queues = "sucursal.central.libros")
    public void recibirAlertaLibrosCentral(String mensaje) {
        System.out.println("📚 ALERTA LIBROS (TOPIC) en CENTRAL: " + mensaje);
        alertasTopic.get("central").add(0, "📚 " + mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-A.libros")
    public void recibirAlertaLibrosA(String mensaje) {
        System.out.println("📚 ALERTA LIBROS (TOPIC) en SUCURSAL-A: " + mensaje);
        alertasTopic.get("sucursal-A").add(0, "📚 " + mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-B.libros")
    public void recibirAlertaLibrosB(String mensaje) {
        System.out.println("📚 ALERTA LIBROS (TOPIC) en SUCURSAL-B: " + mensaje);
        alertasTopic.get("sucursal-B").add(0, "📚 " + mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-C.libros")
    public void recibirAlertaLibrosC(String mensaje) {
        System.out.println("📚 ALERTA LIBROS (TOPIC) en SUCURSAL-C: " + mensaje);
        alertasTopic.get("sucursal-C").add(0, "📚 " + mensaje);
    }

    // === FANOUT EXCHANGE - Broadcasts (TODAS las sucursales) ===

    @RabbitListener(queues = "sucursal.central.broadcast")
    public void recibirBroadcastCentral(String mensaje) {
        System.out.println("📢 BROADCAST (FANOUT) en CENTRAL: " + mensaje);
        broadcastsFanout.get("central").add(0, mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-A.broadcast")
    public void recibirBroadcastA(String mensaje) {
        System.out.println("📢 BROADCAST (FANOUT) en SUCURSAL-A: " + mensaje);
        broadcastsFanout.get("sucursal-A").add(0, mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-B.broadcast")
    public void recibirBroadcastB(String mensaje) {
        System.out.println("📢 BROADCAST (FANOUT) en SUCURSAL-B: " + mensaje);
        broadcastsFanout.get("sucursal-B").add(0, mensaje);
    }

    @RabbitListener(queues = "sucursal.sucursal-C.broadcast")
    public void recibirBroadcastC(String mensaje) {
        System.out.println("📢 BROADCAST (FANOUT) en SUCURSAL-C: " + mensaje);
        broadcastsFanout.get("sucursal-C").add(0, mensaje);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.central.respuestas", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.respuestas}", type = ExchangeTypes.DIRECT),
            key = "respuesta.central"
    ))
    public void recibirRespuestaCentral(String mensaje) {
        System.out.println("📋 RESPUESTA INVENTARIO en CENTRAL: " + mensaje);
        // Aquí podrías almacenar las respuestas si las quieres mostrar en la UI
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.sucursal-A.respuestas", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.respuestas}", type = ExchangeTypes.DIRECT),
            key = "respuesta.sucursal-A"
    ))
    public void recibirRespuestaA(String mensaje) {
        System.out.println("📋 RESPUESTA INVENTARIO en SUCURSAL-A: " + mensaje);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.sucursal-B.respuestas", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.respuestas}", type = ExchangeTypes.DIRECT),
            key = "respuesta.sucursal-B"
    ))
    public void recibirRespuestaB(String mensaje) {
        System.out.println("📋 RESPUESTA INVENTARIO en SUCURSAL-B: " + mensaje);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.sucursal-C.respuestas", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.respuestas}", type = ExchangeTypes.DIRECT),
            key = "respuesta.sucursal-C"
    ))
    public void recibirRespuestaC(String mensaje) {
        System.out.println("📋 RESPUESTA INVENTARIO en SUCURSAL-C: " + mensaje);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.central.agotados", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.topic}", type = ExchangeTypes.TOPIC),
            key = "producto.agotado.*"
    ))
    public void recibirAlertaAgotadoCentral(String mensaje) {
        System.out.println("🚫 ALERTA AGOTADO en CENTRAL: " + mensaje);
        alertasAgotado.get("central").add(0, "🚫 " + mensaje);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.sucursal-A.agotados", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.topic}", type = ExchangeTypes.TOPIC),
            key = "producto.agotado.*"
    ))
    public void recibirAlertaAgotadoA(String mensaje) {
        System.out.println("🚫 ALERTA AGOTADO en SUCURSAL-A: " + mensaje);
        alertasAgotado.get("sucursal-A").add(0, "🚫 " + mensaje);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.sucursal-B.agotados", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.topic}", type = ExchangeTypes.TOPIC),
            key = "producto.agotado.*"
    ))
    public void recibirAlertaAgotadoB(String mensaje) {
        System.out.println("🚫 ALERTA AGOTADO en SUCURSAL-B: " + mensaje);
        alertasAgotado.get("sucursal-B").add(0, "🚫 " + mensaje);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "sucursal.sucursal-C.agotados", durable = "true"),
            exchange = @Exchange(value = "${app.rabbitmq.exchange.topic}", type = ExchangeTypes.TOPIC),
            key = "producto.agotado.*"
    ))
    public void recibirAlertaAgotadoC(String mensaje) {
        System.out.println("🚫 ALERTA AGOTADO en SUCURSAL-C: " + mensaje);
        alertasAgotado.get("sucursal-C").add(0, "🚫 " + mensaje);
    }

    // Métodos para obtener los mensajes
    public List<Pedido> getPedidosDirect(String sucursalId) {
        return pedidosDirect.getOrDefault(sucursalId, new ArrayList<>());
    }

    public List<String> getAlertasTopic(String sucursalId) {
        return alertasTopic.getOrDefault(sucursalId, new ArrayList<>());
    }

    public List<String> getBroadcastsFanout(String sucursalId) {
        return broadcastsFanout.getOrDefault(sucursalId, new ArrayList<>());
    }

    public List<String> getRespuestasInventario(String sucursalId) {
        return respuestasInventario.getOrDefault(sucursalId, new ArrayList<>());
    }

    public List<String> getAlertasAgotado(String sucursalId) {
        return alertasAgotado.getOrDefault(sucursalId, new ArrayList<>());
    }
}
