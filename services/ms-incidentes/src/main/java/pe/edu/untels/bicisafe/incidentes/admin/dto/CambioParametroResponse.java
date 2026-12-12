package pe.edu.untels.bicisafe.incidentes.admin.dto;

import java.time.Instant;
import java.util.UUID;

public record CambioParametroResponse(
        UUID id,
        String clave,
        String valorAnterior,
        String valorNuevo,
        String usuarioNombre,
        Instant fechaCambio) {
}
