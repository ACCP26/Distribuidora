package com.ucentral.distribuidoraaccp.command.service;

import com.ucentral.distribuidoraaccp.shared.model.Sucursal;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SucursalService {

    private Map<String, Sucursal> sucursales = new HashMap<>();

    @PostConstruct
    public void init() {
        // Inicializar las sucursales
        sucursales.put("central", new Sucursal("central", "Central Principal", "Ciudad Central", "central"));
        sucursales.put("sucursal-A", new Sucursal("sucursal-A", "Sucursal Norte", "Zona Norte", "sucursal.A"));
        sucursales.put("sucursal-B", new Sucursal("sucursal-B", "Sucursal Sur", "Zona Sur", "sucursal.B"));
        sucursales.put("sucursal-C", new Sucursal("sucursal-C", "Sucursal Este", "Zona Este", "sucursal.C"));
    }

    public Sucursal getSucursal(String id) {
        return sucursales.get(id);
    }

    public List<Sucursal> getTodasSucursales() {
        return new ArrayList<>(sucursales.values());
    }

    public List<Sucursal> getSucursalesExcepto(String excluirId) {
        return sucursales.values().stream()
                .filter(s -> !s.getId().equals(excluirId))
                .collect(Collectors.toList());
    }
}