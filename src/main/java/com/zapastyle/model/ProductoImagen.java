package com.zapastyle.model;

import jakarta.persistence.*;

@Entity
@Table(name = "producto_imagenes")
public class ProductoImagen {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;
    
    @Column(nullable = false)
    private String url;
    
    @Column(name = "es_principal")
    private boolean esPrincipal = false;
    
    @Column(name = "orden")
    private Integer orden = 0;

    public ProductoImagen() {}

    public ProductoImagen(Long id, Producto producto, String url, boolean esPrincipal, Integer orden) {
        this.id = id;
        this.producto = producto;
        this.url = url;
        this.esPrincipal = esPrincipal;
        this.orden = orden;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public boolean isEsPrincipal() { return esPrincipal; }
    public void setEsPrincipal(boolean esPrincipal) { this.esPrincipal = esPrincipal; }
    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
}
