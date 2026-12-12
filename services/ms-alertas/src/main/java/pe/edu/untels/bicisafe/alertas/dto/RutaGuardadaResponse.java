package pe.edu.untels.bicisafe.alertas.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import pe.edu.untels.bicisafe.alertas.domain.RutaGuardada;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Public response for a saved frequent route. */
public record RutaGuardadaResponse(
        UUID id, String nombre, String origenNombre, String destinoNombre,
        Double latOrigen, Double lngOrigen, Double latDestino, Double lngDestino,
        Double distanciaKm, Long duracionMin, List<double[]> puntos,
        Instant fechaCreacion) {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static RutaGuardadaResponse desde(RutaGuardada entidad) {
        List<double[]> pts;
        try {
            pts = MAPPER.readValue(entidad.getGeometriaJson(), new TypeReference<List<double[]>>() {});
        } catch (Exception e) {
            pts = List.of();
        }
        return new RutaGuardadaResponse(
                entidad.getId(), entidad.getNombre(), entidad.getOrigenNombre(),
                entidad.getDestinoNombre(), entidad.getLatOrigen(), entidad.getLngOrigen(),
                entidad.getLatDestino(), entidad.getLngDestino(), entidad.getDistanciaKm(),
                entidad.getDuracionMin(), pts, entidad.getFechaCreacion());
    }
}