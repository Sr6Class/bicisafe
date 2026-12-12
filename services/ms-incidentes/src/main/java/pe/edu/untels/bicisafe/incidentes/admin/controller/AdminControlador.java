package pe.edu.untels.bicisafe.incidentes.admin.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import jakarta.validation.Valid;
import pe.edu.untels.bicisafe.incidentes.admin.dto.ActualizarParametroRequest;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CambioParametroResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CategoriaRequest;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CategoriaResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.EstadisticasIncidentesResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.EstadisticasUsuariosResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.ParametroResponse;
import pe.edu.untels.bicisafe.incidentes.admin.service.ServicioAdmin;
import pe.edu.untels.bicisafe.usuarios.seguridad.UsuarioAutenticado;

/**
 * REST API for the ADMIN panel. Every route under /api/v1/admin is restricted to the
 * ADMIN role by security configuration.
 *
 * @apiv1.tag HU-18: Parámetros comunitarios
 */
@RestController
@RequestMapping("/api/v1/admin")
@ConditionalOnProperty(name = "app.modulo", havingValue = "incidentes")
public class AdminControlador {

    private final ServicioAdmin servicioAdmin;

    public AdminControlador(ServicioAdmin servicioAdmin) {
        this.servicioAdmin = servicioAdmin;
    }

    @GetMapping("/parametros")
    public List<ParametroResponse> listarParametros() {
        return servicioAdmin.listarParametros();
    }

    @PutMapping("/parametros")
    @ResponseStatus(HttpStatus.OK)
    public ParametroResponse actualizarParametro(
            @Valid @RequestBody ActualizarParametroRequest solicitud,
            @AuthenticationPrincipal UsuarioAutenticado admin) {
        return servicioAdmin.actualizarParametro(solicitud.clave(), solicitud, admin);
    }

    @GetMapping("/parametros/historial")
    public List<CambioParametroResponse> historialParametros() {
        return servicioAdmin.historialParametros();
    }

    /* ---- HU-19: Gestión de categorías ---- */

    @GetMapping("/categorias")
    public List<CategoriaResponse> listarCategorias() {
        return servicioAdmin.listarCategorias();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crearCategoria(@Valid @RequestBody CategoriaRequest solicitud) {
        return servicioAdmin.crearCategoria(solicitud);
    }

    @PutMapping("/categorias/{codigo}")
    public CategoriaResponse actualizarCategoria(
            @PathVariable String codigo,
            @Valid @RequestBody CategoriaRequest solicitud) {
        return servicioAdmin.actualizarCategoria(codigo, solicitud);
    }

    /* ---- HU-20: Estadísticas ---- */

    @GetMapping("/estadisticas/incidentes")
    public EstadisticasIncidentesResponse estadisticasIncidentes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant hasta) {
        return servicioAdmin.estadisticasIncidentes(desde, hasta);
    }

    @GetMapping("/estadisticas/usuarios")
    public EstadisticasUsuariosResponse estadisticasUsuarios() {
        return servicioAdmin.estadisticasUsuarios();
    }
}
