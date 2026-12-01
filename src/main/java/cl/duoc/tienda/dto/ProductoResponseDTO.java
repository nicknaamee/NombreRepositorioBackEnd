package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.Producto;
import java.math.BigDecimal;

/**
 * DTO de respuesta para /v1/productos.
 * Devuelve los nombres exactos de atributos que espera el frontend:
 * codigo, nombre, descripcion, precio, stock, critico, categoria (String), imagen.
 */
public class ProductoResponseDTO {

    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private Integer stock;
    private Integer critico;
    private String categoria;
    private Long categoriaId;
    private String imagen;

    public static ProductoResponseDTO desdeEntidad(Producto p) {
        ProductoResponseDTO dto = new ProductoResponseDTO();
        poblarCamposBase(dto, p);
        return dto;
    }

    protected static void poblarCamposBase(ProductoResponseDTO dto, Producto p) {
        dto.id = p.getId();
        dto.codigo = p.getCodigo();
        dto.nombre = p.getNombre();
        dto.descripcion = p.getDescripcion();
        dto.precio = p.getPrecio();
        dto.stock = p.getStock();
        dto.critico = p.getCritico();
        dto.categoria = p.getCategoria() != null ? p.getCategoria().getNombre() : "";
        dto.categoriaId = p.getCategoria() != null ? p.getCategoria().getId() : null;
        dto.imagen = p.getImagen();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getCritico() {
        return critico;
    }

    public void setCritico(Integer critico) {
        this.critico = critico;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}
