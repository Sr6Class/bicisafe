package pe.edu.untels.bicisafe.incidentes.controller;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import pe.edu.untels.bicisafe.usuarios.seguridad.UsuarioAutenticado;
import pe.edu.untels.bicisafe.incidentes.dto.IncidenteRequest;
import pe.edu.untels.bicisafe.incidentes.dto.IncidenteResponse;
import pe.edu.untels.bicisafe.incidentes.dto.SolicitudDenuncia;
import pe.edu.untels.bicisafe.incidentes.service.IncidenteService;

/**
 * REST controller for reporting, viewing, voting, and moderating road incidents.
 */
@RestController
@RequestMapping("/api/incidentes")
public class IncidenteControlador {

    private final IncidenteService incidenteService;

    public IncidenteControlador(IncidenteService incidenteService) {
        this.incidenteService = incidenteService;
    }

    /**
     * Public endpoint to retrieve all active incidents to render on the map.
     */
    @GetMapping("/activos")
    public List<IncidenteResponse> listarActivos() {
        return incidenteService.listarActivos().stream()
                .map(IncidenteResponse::desde)
                .toList();
    }

    /**
     * Retrieves all incidents including disputed or history for the consensus feed.
     */
    @GetMapping
    public List<IncidenteResponse> listarTodos() {
        return incidenteService.listarTodos().stream()
                .map(IncidenteResponse::desde)
                .toList();
    }

    /**
     * Filter incidents near a given route geometry (HU-09).
     */
    @PostMapping("/en-ruta")
    public List<IncidenteResponse> listarEnRuta(
            @RequestBody List<double[]> puntos,
            @RequestParam(defaultValue = "150.0") double radioMetros) {
        return incidenteService.listarIncidentesCercanosARuta(puntos, radioMetros).stream()
                .map(IncidenteResponse::desde)
                .toList();
    }

    /**
     * Reports a new road incident.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenteResponse reportar(
            @Valid @RequestBody IncidenteRequest solicitud,
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
            Principal principal) {
        String nombreAutor = usuarioAutenticado != null ? usuarioAutenticado.correo()
                : (principal != null ? principal.getName() : "Ciclista Urbano");
        UUID usuarioId = usuarioAutenticado != null ? usuarioAutenticado.id() : null;
        return IncidenteResponse.desde(incidenteService.reportarIncidente(solicitud, nombreAutor, usuarioId));
    }

    /**
     * Confirms an incident report (+1 community consensus vote).
     */
    @PostMapping("/{id}/confirmar")
    public IncidenteResponse confirmar(
            @PathVariable UUID id,
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        UUID usuarioId = usuarioAutenticado != null ? usuarioAutenticado.id() : null;
        return IncidenteResponse.desde(incidenteService.confirmarIncidente(id, usuarioId));
    }

    /**
     * Marks an incident as resolved/cleared so it is removed from the active map.
     */
    @PostMapping("/{id}/resolver")
    public IncidenteResponse resolver(
            @PathVariable UUID id,
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        UUID usuarioId = usuarioAutenticado != null ? usuarioAutenticado.id() : null;
        return IncidenteResponse.desde(incidenteService.resolverIncidente(id, usuarioId));
    }

    /**
     * Reports/flags an incident as inappropriate, fake or duplicate (HU-14).
     */
    @PostMapping("/{id}/denunciar")
    public IncidenteResponse denunciar(
            @PathVariable UUID id,
            @Valid @RequestBody SolicitudDenuncia solicitud,
            @AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        UUID usuarioId = usuarioAutenticado != null ? usuarioAutenticado.id() : null;
        return IncidenteResponse.desde(incidenteService.denunciarIncidente(
                id, usuarioId, solicitud.motivo(), solicitud.comentario()));
    }
}
