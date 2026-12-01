package cl.duoc.tienda.repository;

import cl.duoc.tienda.entity.DetalleBoleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio Spring Data JPA para DetalleBoleta.
 * Permite desvincular el producto cuando este se elimina del catalogo,
 * conservando intacto el historial de la boleta.
 */
public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {

    List<DetalleBoleta> findByProductoId(Long productoId);
}
