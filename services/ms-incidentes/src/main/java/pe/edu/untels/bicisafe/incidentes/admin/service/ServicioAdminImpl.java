package pe.edu.untels.bicisafe.incidentes.admin.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.untels.bicisafe.incidentes.admin.domain.CambioParametro;
import pe.edu.untels.bicisafe.incidentes.admin.domain.CategoriaConfig;
import pe.edu.untels.bicisafe.incidentes.admin.domain.ParametroComunitario;
import pe.edu.untels.bicisafe.incidentes.admin.dto.ActualizarParametroRequest;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CambioParametroResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CategoriaRequest;
import pe.edu.untels.bicisafe.incidentes.admin.dto.CategoriaResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.EstadisticasIncidentesResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.EstadisticasUsuariosResponse;
import pe.edu.untels.bicisafe.incidentes.admin.dto.ParametroResponse;
import pe.edu.untels.bicisafe.incidentes.admin.repository.CambioParametroRepository;
import pe.edu.untels.bicisafe.incidentes.admin.repository.CategoriaConfigRepository;
import pe.edu.untels.bicisafe.incidentes.admin.repository.ParametroComunitarioRepository;
import pe.edu.untels.bicisafe.incidentes.domain.Incidente;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteRepository;
import pe.edu.untels.bicisafe.compartido.excepcion.EntradaInvalidaExcepcion;
import pe.edu.untels.bicisafe.compartido.excepcion.RecursoNoEncontradoExcepcion;
import pe.edu.untels.bicisafe.compartido.excepcion.ValorDuplicadoExcepcion;
import pe.edu.untels.bicisafe.compartido.geo.DistritosLima;
import pe.edu.untels.bicisafe.usuarios.repository.UsuarioRepository;
import pe.edu.untels.bicisafe.usuarios.seguridad.UsuarioAutenticado;

/**
 * ADMIN parameter, audit and category service (HU-18 + HU-19).
 *
 * <p>Category deactivation never deletes or rewrites existing incidents: reports are
 * stored with their original category code.
 *
 * <p>Each parameter change is recorded in the audit log so ADMIN can track who
 * changed what and when.
 */
@Service
@Transactional
public class ServicioAdminImpl implements ServicioAdmin {

    private final ParametroComunitarioRepository parametroRepository;
    private final CambioParametroRepository cambioRepository;
    private final CategoriaConfigRepository categoriaRepository;
    private final IncidenteRepository incidenteRepository;
    private final UsuarioRepository usuarioRepository;

    public ServicioAdminImpl(
            ParametroComunitarioRepository parametroRepository,
            CambioParametroRepository cambioRepository,
            CategoriaConfigRepository categoriaRepository,
            IncidenteRepository incidenteRepository,
            UsuarioRepository usuarioRepository) {
        this.parametroRepository = parametroRepository;
        this.cambioRepository = cambioRepository;
        this.categoriaRepository = categoriaRepository;
        this.incidenteRepository = incidenteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParametroResponse> listarParametros() {
        return parametroRepository.findAll().stream()
                .sorted(Comparator.comparing(ParametroComunitario::getClave))
                .map(p -> new ParametroResponse(p.getClave(), p.getValor(), p.getDescripcion()))
                .toList();
    }

    @Override
    public ParametroResponse actualizarParametro(
            String clave, ActualizarParametroRequest solicitud, UsuarioAutenticado admin) {
        if (clave == null || clave.isBlank()) {
            throw new EntradaInvalidaExcepcion("La clave del parámetro es obligatoria.");
        }
        ParametroComunitario parametro = parametroRepository.findById(clave)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("clave", "Parámetro no encontrado: " + clave));

        String valorNuevo = solicitud.valor() == null ? "" : solicitud.valor().trim();
        validarValor(clave, valorNuevo);

        CambioParametro cambio = new CambioParametro();
        cambio.setClave(clave);
        cambio.setValorAnterior(parametro.getValor());
        cambio.setValorNuevo(valorNuevo);
        cambio.setUsuarioId(admin == null ? null : admin.id());
        cambio.setUsuarioNombre(admin == null ? "sistema" : admin.correo());
        cambio.setFechaCambio(Instant.now());
        cambioRepository.save(cambio);

        parametro.setValor(valorNuevo);
        ParametroComunitario guardado = parametroRepository.save(parametro);
        return new ParametroResponse(guardado.getClave(), guardado.getValor(), guardado.getDescripcion());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CambioParametroResponse> historialParametros() {
        return cambioRepository.findAllByOrderByFechaCambioDesc().stream()
                .map(c -> new CambioParametroResponse(
                        c.getId(), c.getClave(), c.getValorAnterior(), c.getValorNuevo(),
                        c.getUsuarioNombre(), c.getFechaCambio()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categoriaRepository.findAll().stream()
                .sorted(Comparator.comparing(CategoriaConfig::getCodigo))
                .map(ServicioAdminImpl::respuesta)
                .toList();
    }

    @Override
    public CategoriaResponse crearCategoria(CategoriaRequest solicitud) {
        String codigo = solicitud.codigo() == null ? "" : solicitud.codigo().trim().toUpperCase(Locale.ROOT);
        if (codigo.isBlank()) {
            throw new EntradaInvalidaExcepcion("El código de la categoría es obligatorio.");
        }
        if (categoriaRepository.existsById(codigo)) {
            throw new ValorDuplicadoExcepcion("codigo", "Ya existe una categoría con ese código.");
        }
        CategoriaConfig categoria = new CategoriaConfig(
                codigo,
                solicitud.nombre().trim(),
                solicitud.icono(),
                solicitud.vigenciaMinutos() == null ? 120 : solicitud.vigenciaMinutos(),
                solicitud.activa() == null || solicitud.activa());
        return respuesta(categoriaRepository.save(categoria));
    }

    @Override
    public CategoriaResponse actualizarCategoria(String codigo, CategoriaRequest solicitud) {
        CategoriaConfig categoria = categoriaRepository.findById(codigo.toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("codigo", "Categoría no encontrada: " + codigo));
        categoria.setNombre(solicitud.nombre() == null ? categoria.getNombre() : solicitud.nombre().trim());
        categoria.setIcono(solicitud.icono());
        if (solicitud.vigenciaMinutos() != null) {
            categoria.setVigenciaMinutos(solicitud.vigenciaMinutos());
        }
        if (solicitud.activa() != null) {
            categoria.setActiva(solicitud.activa());
        }
        return respuesta(categoriaRepository.save(categoria));
    }

    /* ---- HU-20: Estadísticas ---- */

    @Override
    @Transactional(readOnly = true)
    public EstadisticasIncidentesResponse estadisticasIncidentes(Instant desde, Instant hasta) {
        Instant inicio = desde != null ? desde : Instant.EPOCH;
        Instant fin = hasta != null ? hasta : Instant.now();
        if (inicio.isAfter(fin)) {
            throw new EntradaInvalidaExcepcion("La fecha 'desde' no puede ser posterior a 'hasta'.");
        }

        Map<String, Long> porDistrito = new TreeMap<>();
        Map<String, Long> porCategoria = new TreeMap<>();
        Map<String, Long> porEstado = new TreeMap<>();
        List<Incidente> incidentes = incidenteRepository.findByFechaCreacionBetween(inicio, fin);
        for (Incidente incidente : incidentes) {
            porDistrito.merge(incidente.getDistrito() != null && !incidente.getDistrito().isBlank()
                    ? incidente.getDistrito()
                    : DistritosLima.detectar(incidente.getUbicacionTexto()), 1L, Long::sum);
            porCategoria.merge(String.valueOf(incidente.getCategoria()), 1L, Long::sum);
            porEstado.merge(String.valueOf(incidente.getEstado()), 1L, Long::sum);
        }
        return new EstadisticasIncidentesResponse(
                incidentes.size(), porDistrito, porCategoria, porEstado, inicio, fin);
    }

    @Override
    @Transactional(readOnly = true)
    public EstadisticasUsuariosResponse estadisticasUsuarios() {
        Map<String, Long> porRol = new TreeMap<>();
        Map<String, Long> porEstado = new TreeMap<>();
        var usuarios = usuarioRepository.findAll();
        for (var usuario : usuarios) {
            porRol.merge(String.valueOf(usuario.getRol()), 1L, Long::sum);
            porEstado.merge(String.valueOf(usuario.getEstado()), 1L, Long::sum);
        }
        return new EstadisticasUsuariosResponse(usuarios.size(), porRol, porEstado);
    }

    private static CategoriaResponse respuesta(CategoriaConfig categoria) {
        return new CategoriaResponse(
                categoria.getCodigo(), categoria.getNombre(), categoria.getIcono(),
                categoria.getVigenciaMinutos(), categoria.isActiva());
    }

    private static void validarValor(String clave, String valor) {
        if (valor.isEmpty()) {
            throw new EntradaInvalidaExcepcion("El valor del parámetro no puede estar vacío.");
        }
        try {
            double numero = Double.parseDouble(valor);
            if (numero < 0) {
                throw new EntradaInvalidaExcepcion("El valor del parámetro no puede ser negativo.");
            }
        } catch (NumberFormatException ex) {
            throw new EntradaInvalidaExcepcion("El parámetro '" + clave + "' debe ser numérico.");
        }
    }
}
