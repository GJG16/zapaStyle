package com.zapastyle.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "items_venta")
public class ItemVenta {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venta_id")
    private Venta venta;

    @ManyToOne
    @JoinColumn(name = "producto_id")
    @NotNull
    private Producto producto;

    @NotNull
    @Min(1)
    private Integer cantidad;

    @NotNull
    @Min(0)
    private Double precioUnitarioUSD;

    @NotNull
    @Min(0)
    private Double precioUnitarioPEN;

    // Constructores
    public ItemVenta() {
    }

    // Getters y setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public Venta getVenta() {
        return venta;
    }

    public void setVenta(Venta venta) {
        this.venta = venta;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
        if (producto != null) {
            this.precioUnitarioUSD = producto.getPrecioUSD();
            this.precioUnitarioPEN = producto.getPrecioPEN();
        }
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Double getPrecioUnitarioUSD() {
        return precioUnitarioUSD;
    }

    public void setPrecioUnitarioUSD(Double precioUnitarioUSD) {
        this.precioUnitarioUSD = precioUnitarioUSD;
    }

    public Double getPrecioUnitarioPEN() {
        return precioUnitarioPEN;
    }

    public void setPrecioUnitarioPEN(Double precioUnitarioPEN) {
        this.precioUnitarioPEN = precioUnitarioPEN;
    }

    // M?todos auxiliares
    public Double getTotalUSD() {
        return precioUnitarioUSD * cantidad;
    }

    public Double getTotalPEN() {
        return precioUnitarioPEN * cantidad;
    }
}
