package pe.edu.untels.bicisafe.incidentes.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import pe.edu.untels.bicisafe.incidentes.domain.CategoriaIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.EstadoIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.Incidente;

public interface IncidenteRepository extends JpaRepository<Incidente, UUID> {

    List<Incidente> findByEstadoNotAndFechaExpiracionAfterOrderByFechaCreacionDesc(
            EstadoIncidente estado, Instant ahora);

    List<Incidente> findAllByOrderByFechaCreacionDesc();

    List<Incidente> findByUsuarioIdOrderByFechaCreacionDesc(UUID usuarioId);

    long countByUsuarioId(UUID usuarioId);

    List<Incidente> findByFechaCreacionBetween(Instant desde, Instant hasta);

    long countByUsuarioIdAndFechaCreacionAfter(UUID usuarioId, Instant desde);

    List<Incidente> findByUsuarioIdAndCategoriaAndFechaCreacionAfter(
            UUID usuarioId, CategoriaIncidente categoria, Instant desde);

    @Query("select i from Incidente i where i.estado not in :estados and i.fechaExpiracion > :ahora order by i.fechaCreacion desc")
    List<Incidente> findActivosVigentes(@Param("estados") Collection<EstadoIncidente> estados, @Param("ahora") Instant ahora);

    @Query("select i from Incidente i where i.estado in :estados and i.fechaExpiracion < :antes")
    List<Incidente> findVencidosPorFecha(@Param("estados") Collection<EstadoIncidente> estados, @Param("antes") Instant antes);

    @Query("select i from Incidente i where i.estado = :estado and i.fechaUltimaConfirmacion < :antes")
    List<Incidente> findConfirmadosSinConfirmacionReciente(@Param("estado") EstadoIncidente estado, @Param("antes") Instant antes);
}