package com.zapastyle.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
public class Venta {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVenta> items = new ArrayList<>();

    private Double totalUSD;
    private Double totalPEN;

    // Constructor
    public Venta() {
        this.fecha = LocalDateTime.now();
        this.estado = EstadoPedido.PEDIDO_REALIZADO;
    }

    // Getters y setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public List<ItemVenta> getItems() {
        return items;
    }

    public void setItems(List<ItemVenta> items) {
        this.items = items;
        calculateTotals();
    }

    public Double getTotalUSD() {
        return totalUSD;
    }

    protected void setTotalUSD(Double totalUSD) {
        this.totalUSD = totalUSD;
    }

    public Double getTotalPEN() {
        return totalPEN;
    }

    protected void setTotalPEN(Double totalPEN) {
        this.totalPEN = totalPEN;
    }

    // Helper methods
    public void addItem(ItemVenta item) {
        items.add(item);
        item.setVenta(this);
        calculateTotals();
    }

    public void removeItem(ItemVenta item) {
        items.remove(item);
        item.setVenta(null);
        calculateTotals();
    }

    private void calculateTotals() {
        this.totalUSD = items.stream()
            .mapToDouble(item -> item.getPrecioUnitarioUSD() * item.getCantidad())
            .sum();
        this.totalPEN = items.stream()
            .mapToDouble(item -> item.getPrecioUnitarioPEN() * item.getCantidad())
            .sum();
    }
}
