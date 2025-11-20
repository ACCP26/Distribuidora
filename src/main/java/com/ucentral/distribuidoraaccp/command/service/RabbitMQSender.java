package com.ucentral.distribuidoraaccp.command.service;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ucentral.distribuidoraaccp.shared.model.Pedido;

@Service
public class RabbitMQSender {

    @Autowired
    private AmqpTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange.direct}")
    private String directExchange;

    @Value("${app.rabbitmq.exchange.topic}")
    private String topicExchange;

    @Value("${app.rabbitmq.exchange.fanout}")
    private String fanoutExchange;

    @Value("${app.rabbitmq.exchange.respuestas}")
    private String respuestasExchange;

    public void enviarPedidoDirect(Pedido pedido, String routingKey) {
        rabbitTemplate.convertAndSend(directExchange, routingKey, pedido);
        System.out.println("Pedido enviado via DIRECT a: " + routingKey);
    }

    public void enviarAlertaTopic(String mensaje, String routingKey) {
        rabbitTemplate.convertAndSend(topicExchange, routingKey, mensaje);
        System.out.println("Alerta TOPIC enviada: " + routingKey);
    }

    public void enviarBroadcastFanout(String mensaje) {
        rabbitTemplate.convertAndSend(fanoutExchange, "", mensaje);
        System.out.println("Broadcast FANOUT enviado a todas las sucursales");
    }

    public void enviarRespuestaInventario(String mensaje, String routingKey) {
        rabbitTemplate.convertAndSend("exchange.respuestas", routingKey, mensaje);
        System.out.println("📋 RESPUESTA INVENTARIO enviada a: " + routingKey + " - " + mensaje);
    }
}
