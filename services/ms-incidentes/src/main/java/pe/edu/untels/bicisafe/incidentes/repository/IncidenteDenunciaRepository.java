package pe.edu.untels.bicisafe.incidentes.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.untels.bicisafe.incidentes.domain.IncidenteDenuncia;

/**
 * Spring Data JPA repository for incident moderation reports (HU-14).
 */
public interface IncidenteDenunciaRepository extends JpaRepository<IncidenteDenuncia, UUID> {

    long countByIncidenteId(UUID incidenteId);

    boolean existsByIncidenteIdAndUsuarioId(UUID incidenteId, UUID usuarioId);
}
