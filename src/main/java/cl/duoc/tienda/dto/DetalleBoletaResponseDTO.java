package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.DetalleBoleta;
import java.math.BigDecimal;

/**
 * DTO de respuesta para cada linea de una boleta.
 * Incluye codigo, nombre, precio y cantidad (usados por Administracion.jsx)
 * ademas de precioUnitario y subtotal para mayor claridad en la API.
 */
public class DetalleBoletaResponseDTO {

    private Long id;
    private Long productoId;
    private String codigo;
    private String nombre;
    private BigDecimal precio;
    private BigDecimal precioUnitario;
    private Integer cantidad;
    private BigDecimal subtotal;

    public static DetalleBoletaResponseDTO desdeEntidad(DetalleBoleta d) {
        DetalleBoletaResponseDTO dto = new DetalleBoletaResponseDTO();
        dto.id = d.getId();
        dto.productoId = d.getProducto() != null ? d.getProducto().getId() : null;
        dto.codigo = d.getCodigoProducto();
        dto.nombre = d.getNombreProducto();
        dto.precio = d.getPrecioUnitario();
        dto.precioUnitario = d.getPrecioUnitario();
        dto.cantidad = d.getCantidad();
        dto.subtotal = d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()));
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
