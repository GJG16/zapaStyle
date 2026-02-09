package com.zapastyle.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "producto_tallas")
public class ProductoTalla {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;
    
    @NotNull
    @Column(nullable = false)
    private String talla; // Ej: "36", "37", "38", "39", "40", "41", "42", "43", "44", "45"
    
    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer stock;
    
    // Para tallas especiales como "S", "M", "L", "XL" si se vende ropa
    private String descripcion;
    
    public ProductoTalla() {
        this.stock = 0;
    }
    
    public ProductoTalla(Producto producto, String talla, Integer stock) {
        this.producto = producto;
        this.talla = talla;
        this.stock = stock;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    // Método auxiliar para verificar disponibilidad
    public boolean isDisponible() {
        return this.stock != null && this.stock > 0;
    }
    
    // Método para reducir stock
    public void reducirStock(int cantidad) {
        if (this.stock >= cantidad) {
            this.stock -= cantidad;
        } else {
            throw new IllegalArgumentException("Stock insuficiente para la talla " + this.talla);
        }
    }
    
    // Método para aumentar stock
    public void aumentarStock(int cantidad) {
        this.stock += cantidad;
    }
}
