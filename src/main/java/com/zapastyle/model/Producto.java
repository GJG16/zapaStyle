package com.zapastyle.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productos")
public class Producto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    private String nombre;
    
    @NotNull
    private String marca;
    
    private String descripcion;
    
    @NotNull
    private String categoria;
    
    private String imagen;
    
    @NotNull
    @Min(0)
    @jakarta.persistence.Column(name = "preciousd")
    private Double precioUSD;
    
    @NotNull
    @Min(0)
    @jakarta.persistence.Column(name = "preciopen")
    private Double precioPEN;
    
    @NotNull
    @Min(0)
    private Integer stock;
    
    @Deprecated // Ya no se usa, ahora las tallas se gestionan en ProductoTalla
    private String talla; // Talla del producto (S, M, L, XL para ropa o números para zapatos)
    
    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductoTalla> tallas = new ArrayList<>();
    
    public Producto() {
        this.stock = 0;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    
    public String getMarca() {
        return marca;
    }
    
    public void setMarca(String marca) {
        this.marca = marca;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
    
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getCategoria() {
        return categoria;
    }
    
    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
    
    public String getImagen() {
        return imagen;
    }
    
    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
    
    public Double getPrecioUSD() {
        return precioUSD;
    }
    
    public void setPrecioUSD(Double precioUSD) {
        this.precioUSD = precioUSD;
        if (precioUSD != null) {
            this.precioPEN = precioUSD * 3.70;
        }
    }
    
    public Double getPrecioPEN() {
        return precioPEN;
    }
    
    public void setPrecioPEN(Double precioPEN) {
        this.precioPEN = precioPEN;
    }
    
    public Integer getStock() {
        return stock;
    }
    
    public void setStock(Integer stock) {
        this.stock = stock;
    }
    
    public String getTalla() {
        return talla;
    }
    
    public void setTalla(String talla) {
        this.talla = talla;
    }
    
    // Métodos para gestionar tallas
    public List<ProductoTalla> getTallas() {
        return tallas;
    }
    
    public void setTallas(List<ProductoTalla> tallas) {
        this.tallas = tallas;
    }
    
    public void addTalla(ProductoTalla talla) {
        tallas.add(talla);
        talla.setProducto(this);
    }
    
    public void removeTalla(ProductoTalla talla) {
        tallas.remove(talla);
        talla.setProducto(null);
    }
    
    // Método auxiliar para obtener stock total de todas las tallas
    public Integer getStockTotal() {
        if (tallas == null || tallas.isEmpty()) {
            return stock; // Si no hay tallas, usar el stock general
        }
        return tallas.stream()
                .mapToInt(ProductoTalla::getStock)
                .sum();
    }
    
    // Método auxiliar para verificar si tiene tallas configuradas
    public boolean tieneTallas() {
        return tallas != null && !tallas.isEmpty();
    }
    
    // Método para actualizar o crear una talla específica
    public boolean actualizarStockTalla(String talla, Integer nuevoStock) {
        if (tallas == null) {
            tallas = new ArrayList<>();
        }
        
        // Buscar si la talla ya existe
        ProductoTalla tallaExistente = tallas.stream()
                .filter(t -> t.getTalla().equals(talla))
                .findFirst()
                .orElse(null);
        
        if (tallaExistente != null) {
            // Actualizar stock de talla existente
            tallaExistente.setStock(nuevoStock);
        } else {
            // Crear nueva talla
            ProductoTalla nuevaTalla = new ProductoTalla();
            nuevaTalla.setTalla(talla);
            nuevaTalla.setStock(nuevoStock);
            nuevaTalla.setProducto(this);
            tallas.add(nuevaTalla);
        }
        
        // Recalcular el stock general sumando todas las tallas
        recalcularStockGeneral();
        
        return true;
    }
    
    // Método para recalcular el stock general del producto sumando todas las tallas
    public void recalcularStockGeneral() {
        if (tallas == null || tallas.isEmpty()) {
            // Si no hay tallas, mantener el stock actual
            return;
        }
        
        // Sumar el stock de todas las tallas
        int stockTotal = tallas.stream()
                .mapToInt(ProductoTalla::getStock)
                .sum();
        
        this.stock = stockTotal;
    }
}
