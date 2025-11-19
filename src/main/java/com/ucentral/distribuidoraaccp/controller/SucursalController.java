package com.ucentral.distribuidoraaccp.controller;

import com.ucentral.distribuidoraaccp.service.ProcesadorPedidosService;
import com.ucentral.distribuidoraaccp.service.RabbitMQReceiver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.ucentral.distribuidoraaccp.model.Pedido;
import com.ucentral.distribuidoraaccp.model.Sucursal;
import com.ucentral.distribuidoraaccp.service.RabbitMQSender;
import com.ucentral.distribuidoraaccp.service.SucursalService;
import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class SucursalController {

    @Autowired
    private RabbitMQSender rabbitMQSender;

    @Autowired
    private SucursalService sucursalService;

    @Autowired
    private RabbitMQReceiver rabbitMQReceiver; // NUEVO

    @Autowired
    private ProcesadorPedidosService procesadorPedidosService;

    @GetMapping("/")
    public String index(Authentication authentication, Model model) {
        String sucursalId = authentication.getName();
        var sucursal = sucursalService.getSucursal(sucursalId);

        model.addAttribute("sucursal", sucursal);
        // NO pasar un objeto Pedido - en su lugar pasar un DTO o usar @RequestParam
        model.addAttribute("sucursalesDestino", sucursalService.getSucursalesExcepto(sucursalId));

        // Obtener mensajes REALES de RabbitMQ
        model.addAttribute("pedidosRecibidos", rabbitMQReceiver.getPedidosDirect(sucursalId));
        model.addAttribute("alertasRecibidas", rabbitMQReceiver.getAlertasTopic(sucursalId));
        model.addAttribute("broadcastsRecibidos", rabbitMQReceiver.getBroadcastsFanout(sucursalId));
        model.addAttribute("respuestasInventario", rabbitMQReceiver.getRespuestasInventario(sucursalId));
        model.addAttribute("alertasAgotado", rabbitMQReceiver.getAlertasAgotado(sucursalId));

        model.addAttribute("esCentral", "central".equals(sucursalId));

        return "index";
    }

    @PostMapping("/enviar-pedido")
    public String enviarPedido(@RequestParam String producto,
                               @RequestParam Integer cantidad,
                               @RequestParam String sucursalDestino,
                               @RequestParam String tipo,
                               Authentication authentication) {
        String sucursalOrigen = authentication.getName();

        // Crear el pedido con los parámetros recibidos
        Pedido pedido = new Pedido(sucursalOrigen, sucursalDestino, producto, cantidad, tipo);

        String routingKey = "sucursal." + sucursalDestino;
        rabbitMQSender.enviarPedidoDirect(pedido, routingKey);

        return "redirect:/";
    }

    @PostMapping("/enviar-alerta")
    public String enviarAlerta(@RequestParam String tipoProducto,
                               @RequestParam String mensaje,
                               Authentication authentication) {
        String sucursalOrigen = authentication.getName();
        String mensajeCompleto = "[" + sucursalOrigen + "] " + mensaje;
        String routingKey = "producto." + tipoProducto + ".stock";

        rabbitMQSender.enviarAlertaTopic(mensajeCompleto, routingKey);

        return "redirect:/";
    }

    @PostMapping("/enviar-broadcast")
    public String enviarBroadcast(@RequestParam String mensaje, Authentication authentication) {
        String sucursalOrigen = authentication.getName();

        if (!"central".equals(sucursalOrigen)) {
            throw new AccessDeniedException("Solo la central puede enviar broadcasts");
        }

        String mensajeCompleto = "📢 CENTRAL: " + mensaje;
        rabbitMQSender.enviarBroadcastFanout(mensajeCompleto);

        return "redirect:/";
    }
}