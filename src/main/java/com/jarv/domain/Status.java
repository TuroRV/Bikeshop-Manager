package com.jarv.domain;

public enum Status {
    CREATED("Creado"),
    IN_REPAIR("En reparación"),
    READY("Listo"),
    DELIVERED("Entregado");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
