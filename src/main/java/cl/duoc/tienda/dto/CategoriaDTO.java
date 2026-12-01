package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.Categoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para crear, actualizar y listar categorias del catalogo.
 */
public class CategoriaDTO {

    private Long id;

    @NotBlank(message = "El nombre de la categoria es obligatorio.")
    @Size(max = 60, message = "El nombre no puede superar los 60 caracteres.")
    private String nombre;

    @Size(max = 300, message = "La descripcion no puede superar los 300 caracteres.")
    private String descripcion = "";

    public static CategoriaDTO desdeEntidad(Categoria c) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.id = c.getId();
        dto.nombre = c.getNombre();
        dto.descripcion = c.getDescripcion();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
