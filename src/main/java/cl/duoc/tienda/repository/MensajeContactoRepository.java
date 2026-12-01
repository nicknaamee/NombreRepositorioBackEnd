package cl.duoc.tienda.repository;

import cl.duoc.tienda.entity.MensajeContacto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio Spring Data JPA para MensajeContacto.
 */
public interface MensajeContactoRepository extends JpaRepository<MensajeContacto, Long> {

    List<MensajeContacto> findAllByOrderByFechaDesc();
}
