package cl.duoc.tienda.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Enumeracion de roles del sistema segun la pauta (IE3.1.1 / IE3.3.1).
 * Mantiene los nombres internos en mayusculas para Spring Security (ROLE_ADMINISTRADOR, etc.)
 * y serializa la etiqueta exacta esperada por el frontend ("Administrador", "Vendedor", "Cliente").
 */
public enum Rol {
    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor"),
    CLIENTE("Cliente");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte el rol al formato estandar de autoridad de Spring Security.
     */
    public String toAuthority() {
        return "ROLE_" + name();
    }

    /**
     * Permite recibir en JSON tanto "ADMINISTRADOR" como "Administrador" (insensible a mayusculas).
     */
    @JsonCreator
    public static Rol fromString(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String normalizado = valor.trim();
        for (Rol r : values()) {
            if (r.name().equalsIgnoreCase(normalizado) || r.etiqueta.equalsIgnoreCase(normalizado)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rol invalido: " + valor + ". Valores permitidos: ADMINISTRADOR, VENDEDOR, CLIENTE.");
    }
}
