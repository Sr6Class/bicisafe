package pe.edu.untels.bicisafe.incidentes.service;

import java.util.List;
import java.util.UUID;

import pe.edu.untels.bicisafe.incidentes.domain.Incidente;
import pe.edu.untels.bicisafe.incidentes.dto.FotoAdjunta;
import pe.edu.untels.bicisafe.incidentes.dto.IncidenteRequest;

public interface IncidenteService {

    List<Incidente> listarActivos();
    List<Incidente> listarTodos();
    List<Incidente> listarPorUsuario(UUID usuarioId);
    long contarPorUsuario(UUID usuarioId);
    Incidente reportarIncidente(IncidenteRequest solicitud, String nombreAutor);
    Incidente reportarIncidente(IncidenteRequest solicitud, String nombreAutor, UUID usuarioId);
    Incidente reportarIncidente(IncidenteRequest solicitud, String nombreAutor, UUID usuarioId, FotoAdjunta foto);
    Incidente confirmarIncidente(UUID id);
    Incidente confirmarIncidente(UUID id, UUID usuarioId);
    Incidente resolverIncidente(UUID id);
    Incidente resolverIncidente(UUID id, UUID usuarioId);
    Incidente denunciarIncidente(UUID id, UUID usuarioId, String motivo, String comentario);
    List<Incidente> listarIncidentesCercanosARuta(List<double[]> puntos, double radioMetros);
}