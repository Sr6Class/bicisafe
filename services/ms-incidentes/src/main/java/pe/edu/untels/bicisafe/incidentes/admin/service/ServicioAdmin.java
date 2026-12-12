package pe.edu.untels.bicisafe.incidentes.admin.service;

import java.time.Instant;
import java.util.List;

import pe.edu.untels.bicisafe.incidentes.admin.dto.ActualizarParametroRequest;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CambioParametroResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CategoriaRequest;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CategoriaResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.EstadisticasIncidentesResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.EstadisticasUsuariosResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.ParametroResponse;
import pe.edu.untels.bicisafe.usuarios.seguridad.UsuarioAutenticado;

/** Administrative operations restricted to the ADMIN role. */
public interface ServicioAdmin {

    /** HU-18: Parámetros comunitarios */
    List<ParametroResponse> listarParametros();

    ParametroResponse actualizarParametro(String clave, ActualizarParametroRequest solicitud, UsuarioAutenticado admin);

    List<CambioParametroResponse> historialParametros();

    /** HU-19: Gestión de categorías */
    List<CategoriaResponse> listarCategorias();

    CategoriaResponse crearCategoria(CategoriaRequest solicitud);

    CategoriaResponse actualizarCategoria(String codigo, CategoriaRequest solicitud);

    /** HU-20: Estadísticas */
    EstadisticasIncidentesResponse estadisticasIncidentes(Instant desde, Instant hasta);

    EstadisticasUsuariosResponse estadisticasUsuarios();
}
