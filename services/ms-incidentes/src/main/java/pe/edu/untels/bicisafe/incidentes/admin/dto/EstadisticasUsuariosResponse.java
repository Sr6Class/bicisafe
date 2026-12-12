package pe.edu.untels.bicisafe.incidentes.admin.dto;

import java.util.Map;

public record EstadisticasUsuariosResponse(
        long total,
        Map<String, Long> porRol,
        Map<String, Long> porEstado) {
}
