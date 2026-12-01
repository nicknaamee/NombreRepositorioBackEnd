package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.MensajeContacto;
import java.time.LocalDateTime;

/**
 * DTO de salida para mostrar los mensajes recibidos en Administracion.jsx.
 */
public class MensajeResponseDTO {

    private Long id;
    private LocalDateTime fecha;
    private String nombre;
    private String email;
    private String asunto;
    private String mensaje;

    public static MensajeResponseDTO desdeEntidad(MensajeContacto m) {
        MensajeResponseDTO dto = new MensajeResponseDTO();
        dto.id = m.getId();
        dto.fecha = m.getFecha();
        dto.nombre = m.getNombre();
        dto.email = m.getEmail();
        dto.asunto = m.getAsunto();
        dto.mensaje = m.getMensaje();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
