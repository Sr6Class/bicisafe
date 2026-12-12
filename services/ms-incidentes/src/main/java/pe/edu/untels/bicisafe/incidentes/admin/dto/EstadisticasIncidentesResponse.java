package pe.edu.untels.bicisafe.incidentes.admin.dto;

import java.time.Instant;
import java.util.Map;

public record EstadisticasIncidentesResponse(
        long total,
        Map<String, Long> porDistrito,
        Map<String, Long> porCategoria,
        Map<String, Long> porEstado,
        Instant desde,
        Instant hasta) {
}
