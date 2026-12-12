package pe.edu.untels.bicisafe.incidentes.evento;

import java.time.Instant;
import java.util.UUID;

/** Evento de dominio emitido cuando un incidente cambia a CONFIRMADO (HU-17). */
public record EventoIncidente(
        UUID id,
        UUID incidenteId,
        String categoria,
        double latitud,
        double longitud,
        Instant ocurridoEn) {
}
