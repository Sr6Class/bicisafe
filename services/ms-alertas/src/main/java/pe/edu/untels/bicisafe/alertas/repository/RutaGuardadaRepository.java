package pe.edu.untels.bicisafe.alertas.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.untels.bicisafe.alertas.domain.RutaGuardada;

public interface RutaGuardadaRepository extends JpaRepository<RutaGuardada, UUID> {

    List<RutaGuardada> findByUsuarioIdOrderByFechaCreacionDesc(UUID usuarioId);

    Optional<RutaGuardada> findByIdAndUsuarioId(UUID id, UUID usuarioId);

    long countByUsuarioId(UUID usuarioId);
}