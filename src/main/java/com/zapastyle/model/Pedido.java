package com.zapastyle.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private String estado;

    @Column(name = "direccion_envio")
    private String direccionEnvio;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVenta> items = new ArrayList<>();

    private Double totalUSD;
    private Double totalPEN;
    
    // Nuevos campos para el flujo de checkout mejorado
    @Column(name = "delivery_method", nullable = false)
    private String deliveryMethod; // 'DELIVERY' o 'PICKUP'
    
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod; // 'CARD', 'YAPE', 'CASH'
    
    @Column(name = "pickup_code", unique = true)
    private String pickupCode; // Código único para recojo en tienda
    
    @Column(name = "payment_status", nullable = false)
    private String paymentStatus; // 'PENDING', 'PAID'
    
    @Column(name = "yape_operation_number")
    private String yapeOperationNumber; // Número de operación de Yape
    
    @Column(name = "yape_screenshot_url")
    private String yapeScreenshotUrl; // URL de la captura de pago Yape
    
    private Double subtotalUSD;
    private Double subtotalPEN;
    private Double igvUSD;
    private Double igvPEN;

    public Long getId() {
        return id;
    }
    
    // Método para obtener el número de pedido formateado
    public String getNumero() {
        return id != null ? String.format("PED-%05d", id) : "PENDIENTE";
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public void setCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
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

    public void setTotalUSD(Double totalUSD) {
        this.totalUSD = totalUSD;
    }

    public Double getTotalPEN() {
        return totalPEN;
    }

    public void setTotalPEN(Double totalPEN) {
        this.totalPEN = totalPEN;
    }
    
    public String getDeliveryMethod() {
        return deliveryMethod;
    }
    
    public void setDeliveryMethod(String deliveryMethod) {
        this.deliveryMethod = deliveryMethod;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getPickupCode() {
        return pickupCode;
    }
    
    public void setPickupCode(String pickupCode) {
        this.pickupCode = pickupCode;
    }
    
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
    
    public String getYapeOperationNumber() {
        return yapeOperationNumber;
    }
    
    public void setYapeOperationNumber(String yapeOperationNumber) {
        this.yapeOperationNumber = yapeOperationNumber;
    }
    
    public String getYapeScreenshotUrl() {
        return yapeScreenshotUrl;
    }
    
    public void setYapeScreenshotUrl(String yapeScreenshotUrl) {
        this.yapeScreenshotUrl = yapeScreenshotUrl;
    }
    
    public Double getSubtotalUSD() {
        return subtotalUSD;
    }
    
    public void setSubtotalUSD(Double subtotalUSD) {
        this.subtotalUSD = subtotalUSD;
    }
    
    public Double getSubtotalPEN() {
        return subtotalPEN;
    }
    
    public void setSubtotalPEN(Double subtotalPEN) {
        this.subtotalPEN = subtotalPEN;
    }
    
    public Double getIgvUSD() {
        return igvUSD;
    }
    
    public void setIgvUSD(Double igvUSD) {
        this.igvUSD = igvUSD;
    }
    
    public Double getIgvPEN() {
        return igvPEN;
    }
    
    public void setIgvPEN(Double igvPEN) {
        this.igvPEN = igvPEN;
    }

    private void calculateTotals() {
        this.totalUSD = items.stream()
            .mapToDouble(item -> item.getPrecioUnitarioUSD() * item.getCantidad())
            .sum();
        this.totalPEN = items.stream()
            .mapToDouble(item -> item.getPrecioUnitarioPEN() * item.getCantidad())
            .sum();

        // Vincular cada item con este pedido
        items.forEach(item -> item.setPedido(this));
    }
}
