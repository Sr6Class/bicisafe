package pe.edu.untels.bicisafe.incidentes.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.untels.bicisafe.compartido.excepcion.EntradaInvalidaExcepcion;
import pe.edu.untels.bicisafe.compartido.excepcion.RecursoNoEncontradoExcepcion;
import pe.edu.untels.bicisafe.compartido.excepcion.ValorDuplicadoExcepcion;
import pe.edu.untels.bicisafe.compartido.geo.DistritosLima;
import pe.edu.untels.bicisafe.incidentes.admin.service.ServicioParametros;
import pe.edu.untels.bicisafe.incidentes.domain.CategoriaIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.EstadoIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.Incidente;
import pe.edu.untels.bicisafe.incidentes.domain.IncidenteDenuncia;
import pe.edu.untels.bicisafe.incidentes.domain.IncidenteVoto;
import pe.edu.untels.bicisafe.incidentes.domain.ReglasComunitarias;
import pe.edu.untels.bicisafe.incidentes.dto.FotoAdjunta;
import pe.edu.untels.bicisafe.incidentes.dto.IncidenteRequest;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteDenunciaRepository;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteRepository;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteVotoRepository;
import pe.edu.untels.bicisafe.alertas.dto.UsuarioRutaAfectada;
import pe.edu.untels.bicisafe.alertas.service.ServicioRutaGuardada;
import pe.edu.untels.bicisafe.alertas.util.DistanciaUtil;
import pe.edu.untels.bicisafe.usuarios.service.ServicioCorreo;
import pe.edu.untels.bicisafe.usuarios.service.ServicioRegistro;

@Service
@Transactional
public class IncidenteServiceImpl implements IncidenteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(IncidenteServiceImpl.class);
    private static final EnumSet<EstadoIncidente> ESTADOS_ACTIVOS = EnumSet.of(
            EstadoIncidente.PENDIENTE, EstadoIncidente.EN_DISPUTA, EstadoIncidente.CONFIRMADO);

    private final IncidenteRepository incidenteRepository;
    private final IncidenteDenunciaRepository denunciaRepository;
    private final IncidenteVotoRepository incidenteVotoRepository;
    private final ServicioRegistro servicioRegistro;
    private final ServicioCorreo servicioCorreo;
    private final ServicioRutaGuardada servicioRutaGuardada;
    private final ServicioParametros parametros;
    private final ProveedorFotos proveedorFotos;

    public IncidenteServiceImpl(
            IncidenteRepository incidenteRepository,
            IncidenteDenunciaRepository denunciaRepository,
            IncidenteVotoRepository incidenteVotoRepository,
            ServicioRegistro servicioRegistro,
            ServicioCorreo servicioCorreo,
            ServicioRutaGuardada servicioRutaGuardada,
            ServicioParametros parametros,
            ProveedorFotos proveedorFotos) {
        this.incidenteRepository = incidenteRepository;
        this.denunciaRepository = denunciaRepository;
        this.incidenteVotoRepository = incidenteVotoRepository;
        this.servicioRegistro = servicioRegistro;
        this.servicioCorreo = servicioCorreo;
        this.servicioRutaGuardada = servicioRutaGuardada;
        this.parametros = parametros;
        this.proveedorFotos = proveedorFotos;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incidente> listarActivos() {
        return incidenteRepository.findActivosVigentes(ESTADOS_ACTIVOS, Instant.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incidente> listarTodos() {
        return incidenteRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incidente> listarPorUsuario(UUID usuarioId) {
        return incidenteRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarPorUsuario(UUID usuarioId) {
        return incidenteRepository.countByUsuarioId(usuarioId);
    }

    @Override
    public Incidente reportarIncidente(IncidenteRequest solicitud, String nombreAutor) {
        return reportarIncidente(solicitud, nombreAutor, null, null);
    }

    @Override
    public Incidente reportarIncidente(IncidenteRequest solicitud, String nombreAutor, UUID usuarioId) {
        return reportarIncidente(solicitud, nombreAutor, usuarioId, null);
    }

    @Override
    public Incidente reportarIncidente(IncidenteRequest solicitud, String nombreAutor, UUID usuarioId, FotoAdjunta foto) {
        CategoriaIncidente categoria = CategoriaIncidente.fromString(solicitud.categoria());
        if (!parametros.categoriaActiva(categoria.name())) {
            throw new EntradaInvalidaExcepcion("La categoría indicada no está activa.");
        }
        if (usuarioId != null) {
            validarLimitesYDuplicados(usuarioId, categoria, solicitud);
        }

        Incidente entidad = new Incidente();
        entidad.setCategoria(categoria);
        entidad.setDistrito(DistritosLima.detectar(solicitud.ubicacionTexto()));
        entidad.setTitulo(solicitud.titulo());
        entidad.setDescripcion(solicitud.descripcion());
        entidad.setUbicacionTexto(solicitud.ubicacionTexto());
        entidad.setLatitud(solicitud.latitud());
        entidad.setLongitud(solicitud.longitud());
        entidad.setFotoUrl(resolverFoto(solicitud.fotoUrl(), foto));
        entidad.setUsuarioId(usuarioId);
        entidad.setAutorNombre(nombreAutor != null && !nombreAutor.isBlank() ? nombreAutor : "Ciclista Urbano");
        entidad.setAutorReputacion(reputacionDe(usuarioId, 15));
        entidad.setEstado(EstadoIncidente.PENDIENTE);
        entidad.setVotosConfirmar(1);
        entidad.setVotosRechazar(0);
        entidad.setVotosRequeridos(parametros.votosRequeridos());
        entidad.setFechaCreacion(Instant.now());
        entidad.setFechaExpiracion(Instant.now().plus(Math.max(1, parametros.horasSinConfirmar()), ChronoUnit.HOURS));
        entidad.setFechaUltimaConfirmacion(entidad.getFechaCreacion());
        Incidente guardado = incidenteRepository.save(entidad);

        if (usuarioId != null) {
            servicioRegistro.sumarReputacion(usuarioId, 2);
            incidenteVotoRepository.save(new IncidenteVoto(
                    UUID.randomUUID(), guardado.getId(), usuarioId, usuarioId.toString(), "CONFIRMAR", Instant.now()));
        }
        return guardado;
    }

    @Override
    public Incidente confirmarIncidente(UUID id) { return confirmarIncidente(id, null); }

    @Override
    public Incidente confirmarIncidente(UUID id, UUID usuarioId) {
        Incidente entidad = incidenteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("id", "Incidente no encontrado con id: " + id));
        int peso = 1;
        if (usuarioId != null) {
            if (incidenteVotoRepository.existsByIncidenteIdAndUsuarioId(id, usuarioId)) {
                throw new ValorDuplicadoExcepcion("usuarioId", "Ya has votado en este reporte.");
            }
            peso = ReglasComunitarias.pesoVoto(reputacionDe(usuarioId, 0), parametros.reputacionVotoDoble());
            incidenteVotoRepository.save(new IncidenteVoto(
                    UUID.randomUUID(), id, usuarioId, usuarioId.toString(), "CONFIRMAR", Instant.now()));
        }
        boolean estabaConfirmado = entidad.getEstado() == EstadoIncidente.CONFIRMADO;
        entidad.setVotosRequeridos(parametros.votosRequeridos());
        entidad.registrarConfirmacion(peso, parametros.horasTrasConfirmacion());
        Incidente guardado = incidenteRepository.save(entidad);

        if (!estabaConfirmado && guardado.getEstado() == EstadoIncidente.CONFIRMADO) {
            if (guardado.getUsuarioId() != null) servicioRegistro.sumarReputacion(guardado.getUsuarioId(), 5);
            if (guardado.getLatitud() != null && guardado.getLongitud() != null) {
                try {
                    var afectados = servicioRutaGuardada.buscarUsuariosConRutaCercana(
                            guardado.getLatitud(), guardado.getLongitud(), parametros.radioAlertaMetros());
                    for (var a : afectados) servicioCorreo.enviarAlertaIncidenteEnRuta(
                            a.correo(), a.nombre(), a.nombreRuta(), guardado.getCategoria().name(), guardado.getUbicacionTexto());
                } catch (Exception e) {
                    LOGGER.warn("Error enviando alertas de ruta para incidente {}: {}", id, e.getMessage());
                }
            }
        }
        return guardado;
    }

    @Override
    public Incidente resolverIncidente(UUID id) { return resolverIncidente(id, null); }

    @Override
    public Incidente resolverIncidente(UUID id, UUID usuarioId) {
        Incidente entidad = incidenteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("id", "Incidente no encontrado con id: " + id));
        if (usuarioId != null) {
            if (incidenteVotoRepository.existsByIncidenteIdAndUsuarioId(id, usuarioId)) {
                throw new ValorDuplicadoExcepcion("usuarioId", "Ya has votado en este reporte.");
            }
            incidenteVotoRepository.save(new IncidenteVoto(
                    UUID.randomUUID(), id, usuarioId, usuarioId.toString(), "RESOLVER", Instant.now()));
        }
        entidad.setVotosRequeridos(parametros.votosRequeridos());
        entidad.marcarComoResuelto();
        return incidenteRepository.save(entidad);
    }

    @Override
    public Incidente denunciarIncidente(UUID id, UUID usuarioId, String motivo, String comentario) {
        Incidente entidad = incidenteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExcepcion("id", "Incidente no encontrado con id: " + id));
        if (usuarioId != null && denunciaRepository.existsByIncidenteIdAndUsuarioId(id, usuarioId)) {
            throw new EntradaInvalidaExcepcion("Ya has enviado un reporte para este incidente.");
        }
        IncidenteDenuncia denuncia = new IncidenteDenuncia();
        denuncia.setIncidenteId(id);
        denuncia.setUsuarioId(usuarioId);
        denuncia.setMotivo(motivo != null ? motivo.trim().toUpperCase() : "OTRO");
        denuncia.setComentario(comentario);
        denuncia.setFechaCreacion(Instant.now());
        denunciaRepository.save(denuncia);
        entidad.setVotosRequeridos(parametros.votosRequeridos());
        entidad.registrarDenuncia(motivo);
        Incidente guardado = incidenteRepository.save(entidad);
        if (guardado.getEstado() == EstadoIncidente.INVALIDO && guardado.getUsuarioId() != null) {
            servicioRegistro.sumarReputacion(guardado.getUsuarioId(), -5);
        }
        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Incidente> listarIncidentesCercanosARuta(List<double[]> puntos, double radioMetros) {
        List<Incidente> activos = listarActivos();
        if (puntos == null || puntos.isEmpty()) return activos;
        return activos.stream()
                .filter(inc -> inc.getLatitud() != null && inc.getLongitud() != null)
                .filter(inc -> DistanciaUtil.calcularDistanciaMinimaMetros(inc.getLatitud(), inc.getLongitud(), puntos) <= radioMetros)
                .toList();
    }

    private void validarLimitesYDuplicados(UUID usuarioId, CategoriaIncidente categoria, IncidenteRequest solicitud) {
        Instant inicioDelDia = LocalDate.now(ZoneId.systemDefault()).atStartOfDay(ZoneId.systemDefault()).toInstant();
        long reportesHoy = incidenteRepository.countByUsuarioIdAndFechaCreacionAfter(usuarioId, inicioDelDia);
        if (ReglasComunitarias.excedeLimiteDiario(reportesHoy, parametros.maxReportesDiarios()))
            throw new EntradaInvalidaExcepcion("Has alcanzado el límite de " + parametros.maxReportesDiarios() + " reportes por día.");
        Instant desde = Instant.now().minus(Math.max(1, parametros.horasDuplicado()), ChronoUnit.HOURS);
        var recientes = incidenteRepository.findByUsuarioIdAndCategoriaAndFechaCreacionAfter(usuarioId, categoria, desde);
        boolean duplicado = recientes.stream().anyMatch(anterior ->
                anterior.getLatitud() != null && anterior.getLongitud() != null
                        && solicitud.latitud() != null && solicitud.longitud() != null
                        && ReglasComunitarias.esDuplicado(solicitud.latitud(), solicitud.longitud(),
                                anterior.getLatitud(), anterior.getLongitud(), parametros.radioDuplicadoMetros()));
        if (duplicado)
            throw new ValorDuplicadoExcepcion("ubicacion", "Ya reportaste un incidente duplicado de esta categoría muy cerca en las últimas 24 horas.");
    }

    private String resolverFoto(String urlExistente, FotoAdjunta foto) {
        if (foto == null) return urlExistente;
        return proveedorFotos.subirFoto(foto.contenido(), foto.nombreArchivo(), foto.contentType());
    }

    private int reputacionDe(UUID usuarioId, int defecto) {
        try {
            var u = servicioRegistro.obtenerPorId(usuarioId);
            return u != null ? u.reputacion() : defecto;
        } catch (Exception ex) { return defecto; }
    }
}