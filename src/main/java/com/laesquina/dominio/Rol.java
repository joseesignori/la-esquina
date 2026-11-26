package com.laesquina.dominio;

/**
 * Rol de un usuario del sistema (tabla 5 del documento).
 * PROPIETARIO tiene todas las funciones; VENDEDOR solo registra ventas,
 * consulta el stock y ve las alertas.
 */
public enum Rol {
    PROPIETARIO("Propietario"),
    VENDEDOR("Vendedor");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
