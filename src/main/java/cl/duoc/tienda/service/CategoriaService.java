package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.CategoriaDTO;
import cl.duoc.tienda.entity.Categoria;
import cl.duoc.tienda.exception.NegocioException;
import cl.duoc.tienda.exception.RecursoNoEncontradoException;
import cl.duoc.tienda.repository.CategoriaRepository;
import cl.duoc.tienda.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio CRUD para las categorias del catalogo.
 */
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<CategoriaDTO> listarTodas() {
        return categoriaRepository.findAll().stream()
                .map(CategoriaDTO::desdeEntidad)
                .toList();
    }

    public CategoriaDTO obtenerPorId(Long id) {
        return CategoriaDTO.desdeEntidad(buscarEntidad(id));
    }

    public CategoriaDTO crear(CategoriaDTO request) {
        String nombre = request.getNombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new NegocioException("Ya existe una categoria con el nombre: " + nombre, HttpStatus.CONFLICT);
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(request.getDescripcion() == null ? "" : request.getDescripcion().trim());

        return CategoriaDTO.desdeEntidad(categoriaRepository.save(categoria));
    }

    public CategoriaDTO actualizar(Long id, CategoriaDTO request) {
        Categoria existente = buscarEntidad(id);
        String nombre = request.getNombre().trim();

        categoriaRepository.findByNombreIgnoreCase(nombre).ifPresent(c -> {
            if (!c.getId().equals(id)) {
                throw new NegocioException("Ya existe otra categoria con el nombre: " + nombre, HttpStatus.CONFLICT);
            }
        });

        existente.setNombre(nombre);
        existente.setDescripcion(request.getDescripcion() == null ? "" : request.getDescripcion().trim());

        return CategoriaDTO.desdeEntidad(categoriaRepository.save(existente));
    }

    public void eliminar(Long id) {
        Categoria existente = buscarEntidad(id);
        if (!productoRepository.findByCategoriaNombreIgnoreCase(existente.getNombre()).isEmpty()) {
            throw new NegocioException(
                    "No se puede eliminar la categoria porque tiene productos asociados.",
                    HttpStatus.CONFLICT
            );
        }
        categoriaRepository.delete(existente);
    }

    private Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada con id: " + id));
    }
}
