package cl.duoc.tienda.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class RenovacionSesion {
    @Id
    private String huella;
    private Long usuarioId;
    private Instant vence;

    protected RenovacionSesion() {}

    public RenovacionSesion(String huella, Long usuarioId, Instant vence) {
        this.huella = huella;
        this.usuarioId = usuarioId;
        this.vence = vence;
    }

    public Long getUsuarioId() { return usuarioId; }
    public Instant getVence() { return vence; }
}
