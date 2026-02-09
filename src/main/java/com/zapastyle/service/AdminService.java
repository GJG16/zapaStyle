package com.zapastyle.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private UsuarioService usuarioService;

    // Métodos para obtener estadísticas y métricas del panel administrativo
    public long getTotalProductos() {
        return productoService.countTotal();
    }

    public long getPedidosHoy() {
        return ventaService.countPedidosHoy();
    }

    public double getTotalVentasUSD() {
        return ventaService.getTotalVentasUSD();
    }

    public long getTotalUsuarios() {
        return usuarioService.countTotal();
    }
}