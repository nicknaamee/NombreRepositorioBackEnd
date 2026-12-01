package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.Usuario;

/**
 * DTO de respuesta al iniciar sesion o registrarse.
 * Estructura alineada con api.js del frontend:
 * { "token": "...", "tipo": "Bearer", "usuario": { id, nombre, apellidos, email, rol, ... } }
 */
public class AuthResponseDTO {

    private String token;
    private String tokenRenovacion;
    public String getTokenRenovacion() { return tokenRenovacion; }
    public void setTokenRenovacion(String valor) { tokenRenovacion = valor; }

    private String tipo = "Bearer";
    private UsuarioResponseDTO usuario;

    public AuthResponseDTO() {
    }

    public static AuthResponseDTO crear(String token, Usuario entidadUsuario) {
        AuthResponseDTO dto = new AuthResponseDTO();
        dto.token = token;
        dto.usuario = UsuarioResponseDTO.desdeEntidad(entidadUsuario);
        return dto;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public UsuarioResponseDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioResponseDTO usuario) {
        this.usuario = usuario;
    }
}
