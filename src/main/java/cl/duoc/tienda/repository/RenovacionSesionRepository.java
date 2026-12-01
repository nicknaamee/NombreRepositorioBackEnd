package cl.duoc.tienda.repository;

import cl.duoc.tienda.entity.RenovacionSesion;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;

public interface RenovacionSesionRepository extends JpaRepository<RenovacionSesion, String> {
    @Modifying
    @Query("delete from RenovacionSesion r where r.huella = :huella")
    int consumir(@Param("huella") String huella);

    @Modifying
    @Query("delete from RenovacionSesion r where r.vence <= :ahora")
    int eliminarVencidas(@Param("ahora") Instant ahora);
}
