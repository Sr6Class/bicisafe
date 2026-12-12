package pe.edu.untels.bicisafe.usuarios.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import pe.edu.untels.bicisafe.usuarios.domain.Usuario;

/**
 * Safe projection of a {@link Usuario} (never leaks the password hash).
 * In phase 1 (shared BD), incident history is produced by the controller
 * using a lightweight record instead of importing ms-incidentes DTOs.
 */
public record PerfilUsuarioResponse(
        UUID id,
        String correo,
        String nombre,
        String rol,
        int reputacion,
        long totalReportes,
        Instant fechaRegistro,
        List<ReporteSimple> historialReportes) {

    public record ReporteSimple(UUID id, String titulo, String ubicacionTexto, String estado) {
    }
}