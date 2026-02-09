package com.zapastyle.model;

public enum EstadoPedido {
    PEDIDO_REALIZADO("Pedido Realizado", "primary"),
    ENVIANDO("Enviando", "warning"),
    ENTREGADO("Entregado", "success");

    private final String displayName;
    private final String badgeClass;

    EstadoPedido(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
