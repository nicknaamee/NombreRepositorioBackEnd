package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.Producto;

/**
 * DTO enriquecido para /v2/productos.
 * Extiende la respuesta v1 agregando indicadores calculados en el servidor
 * (disponible, stockCritico) y el detalle completo de la categoria.
 */
public class ProductoV2ResponseDTO extends ProductoResponseDTO {

    private boolean disponible;
    private boolean stockCritico;
    private CategoriaDTO categoriaDetalle;

    public static ProductoV2ResponseDTO desdeEntidadV2(Producto p) {
        ProductoV2ResponseDTO dto = new ProductoV2ResponseDTO();
        poblarCamposBase(dto, p);
        dto.disponible = p.getStock() != null && p.getStock() > 0;
        dto.stockCritico = p.getCritico() != null && p.getStock() != null && p.getStock() <= p.getCritico();
        if (p.getCategoria() != null) {
            dto.categoriaDetalle = CategoriaDTO.desdeEntidad(p.getCategoria());
        }
        return dto;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public boolean isStockCritico() {
        return stockCritico;
    }

    public void setStockCritico(boolean stockCritico) {
        this.stockCritico = stockCritico;
    }

    public CategoriaDTO getCategoriaDetalle() {
        return categoriaDetalle;
    }

    public void setCategoriaDetalle(CategoriaDTO categoriaDetalle) {
        this.categoriaDetalle = categoriaDetalle;
    }
}
