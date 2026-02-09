package com.zapastyle.model;

public class CartItem {
    private Long productoId;
    private String nombre;
    private String imagen;
    private String marca;
    private String talla;
    private double precioUSD;
    private double precioPEN;
    private int cantidad;

    // Getters y Setters
    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public double getPrecioUSD() {
        return precioUSD;
    }

    public void setPrecioUSD(double precioUSD) {
        this.precioUSD = precioUSD;
    }

    public double getPrecioPEN() {
        return precioPEN;
    }

    public void setPrecioPEN(double precioPEN) {
        this.precioPEN = precioPEN;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
    
    public CartItem(Long productoId, String nombre, String imagen, String marca, String talla, double precioUSD, double precioPEN, int cantidad) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.imagen = imagen;
        this.marca = marca;
        this.talla = talla;
        this.precioUSD = precioUSD;
        this.precioPEN = precioPEN;
        this.cantidad = cantidad;
    }
    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }
    
    public double getTotalUSD() {
        return precioUSD * cantidad;
    }
    
    public double getTotalPEN() {
        return precioPEN * cantidad;
    }
}