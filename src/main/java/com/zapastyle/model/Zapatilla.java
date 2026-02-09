package com.zapastyle.model;

public class Zapatilla {
    private Long id;
    private String nombre;
    private String marca;
    private double precioUSD;
    private double precioPEN;
    private String categoria;
    private String imagen;
    private int stock;
    private String talla;

    public Zapatilla() {}

    public Zapatilla(Long id, String nombre, String marca, double precioUSD, double precioPEN, String categoria, String imagen, int stock, String talla) {
        this.id = id;
        this.nombre = nombre;
        this.marca = marca;
        this.precioUSD = precioUSD;
        this.precioPEN = precioPEN;
        this.categoria = categoria;
        this.imagen = imagen;
        this.stock = stock;
        this.talla = talla;
    }

    // getters / setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public double getPrecioUSD() { return precioUSD; }
    public void setPrecioUSD(double precioUSD) { this.precioUSD = precioUSD; }
    public double getPrecioPEN() { return precioPEN; }
    public void setPrecioPEN(double precioPEN) { this.precioPEN = precioPEN; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }
}
