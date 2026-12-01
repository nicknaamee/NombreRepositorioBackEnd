package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.Boleta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta para Boleta / Orden de compra.
 * Coincide con la estructura consumida por Cuenta.jsx, FinalizarCompra.jsx y Administracion.jsx.
 */
public class BoletaResponseDTO {

    private Long id;
    private LocalDateTime fecha;
    private String cliente;
    private Long usuario;
    private String usuarioEmail;
    private BigDecimal total;
    private Boolean pagoSimulado;
    private List<DetalleBoletaResponseDTO> lineas;

    public static BoletaResponseDTO desdeEntidad(Boleta b) {
        BoletaResponseDTO dto = new BoletaResponseDTO();
        dto.id = b.getId();
        dto.fecha = b.getFecha();
        dto.cliente = b.getUsuario().getNombre();
        dto.usuario = b.getUsuario().getId();
        dto.usuarioEmail = b.getUsuario().getEmail();
        dto.total = b.getTotal();
        dto.pagoSimulado = b.getPagoSimulado();
        dto.lineas = b.getDetalles().stream()
                .map(DetalleBoletaResponseDTO::desdeEntidad)
                .toList();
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

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public Long getUsuario() {
        return usuario;
    }

    public void setUsuario(Long usuario) {
        this.usuario = usuario;
    }

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public Boolean getPagoSimulado() {
        return pagoSimulado;
    }

    public void setPagoSimulado(Boolean pagoSimulado) {
        this.pagoSimulado = pagoSimulado;
    }

    public List<DetalleBoletaResponseDTO> getLineas() {
        return lineas;
    }

    public void setLineas(List<DetalleBoletaResponseDTO> lineas) {
        this.lineas = lineas;
    }
}
