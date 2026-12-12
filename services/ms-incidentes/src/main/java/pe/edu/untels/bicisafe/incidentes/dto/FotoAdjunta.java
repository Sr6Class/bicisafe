package pe.edu.untels.bicisafe.incidentes.dto;

/** Optional image attached by the cyclist when reporting an incident (HU-11). */
public record FotoAdjunta(byte[] contenido, String nombreArchivo, String contentType) {
}
