package pe.edu.untels.bicisafe.incidentes;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pe.edu.untels.bicisafe.incidentes.ParametrosFijos;
import pe.edu.untels.bicisafe.usuarios.dto.RespuestaUsuario;
import pe.edu.untels.bicisafe.usuarios.service.ServicioCorreo;
import pe.edu.untels.bicisafe.usuarios.service.ServicioRegistro;
import pe.edu.untels.bicisafe.compartido.excepcion.EntradaInvalidaExcepcion;
import pe.edu.untels.bicisafe.compartido.excepcion.RecursoNoEncontradoExcepcion;
import pe.edu.untels.bicisafe.compartido.excepcion.ValorDuplicadoExcepcion;
import pe.edu.untels.bicisafe.incidentes.domain.CategoriaIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.EstadoIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.Incidente;
import pe.edu.untels.bicisafe.incidentes.domain.IncidenteDenuncia;
import pe.edu.untels.bicisafe.incidentes.dto.FotoAdjunta;
import pe.edu.untels.bicisafe.incidentes.dto.IncidenteRequest;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteDenunciaRepository;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteRepository;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteVotoRepository;
import pe.edu.untels.bicisafe.incidentes.service.IncidenteService;
import pe.edu.untels.bicisafe.incidentes.service.IncidenteServiceImpl;
import pe.edu.untels.bicisafe.incidentes.service.ProveedorFotos;
import pe.edu.untels.bicisafe.alertas.dto.UsuarioRutaAfectada;
import pe.edu.untels.bicisafe.alertas.service.ServicioRutaGuardada;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for incident management, community consensus, moderation, limits and alerts.
 */
class IncidenteServiceTest {

    private IncidenteRepository incidenteRepository;
    private IncidenteDenunciaRepository denunciaRepository;
    private IncidenteVotoRepository incidenteVotoRepository;
    private ServicioRegistro servicioRegistro;
    private ServicioCorreo servicioCorreo;
    private ServicioRutaGuardada servicioRutaGuardada;
    private ParametrosFijos parametros;
    private ProveedorFotos proveedorFotos;
    private IncidenteService incidenteService;

    @BeforeEach
    void setUp() {
        incidenteRepository = mock(IncidenteRepository.class);
        denunciaRepository = mock(IncidenteDenunciaRepository.class);
        incidenteVotoRepository = mock(IncidenteVotoRepository.class);
        servicioRegistro = mock(ServicioRegistro.class);
        servicioCorreo = mock(ServicioCorreo.class);
        servicioRutaGuardada = mock(ServicioRutaGuardada.class);
        parametros = new ParametrosFijos();
        proveedorFotos = mock(ProveedorFotos.class);
        incidenteService = new IncidenteServiceImpl(
                incidenteRepository, denunciaRepository, incidenteVotoRepository,
                servicioRegistro, servicioCorreo, servicioRutaGuardada, parametros, proveedorFotos);
    }

    private static IncidenteRequest request(String categoria, double lat, double lng) {
        return new IncidenteRequest(
                categoria,
                "Bache severo en ciclovía",
                "Profundidad de 10 cm con agua estancada",
                "Av. Arequipa, Miraflores, Lima",
                lat, lng, null);
    }

    @Test
    @DisplayName("crear incidente en estado PENDIENTE con un voto inicial del autor")
    void shouldCreatePendingIncidentWhenReported() {
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incidente resultado = incidenteService.reportarIncidente(request("bache", -12.1050, -77.0315), "Carlos Ciclista");

        assertThat(resultado.getCategoria()).isEqualTo(CategoriaIncidente.BACHE);
        assertThat(resultado.getTitulo()).isEqualTo("Bache severo en ciclovía");
        assertThat(resultado.getEstado()).isEqualTo(EstadoIncidente.PENDIENTE);
        assertThat(resultado.getVotosConfirmar()).isEqualTo(1);
        assertThat(resultado.getVotosRechazar()).isEqualTo(0);
        assertThat(resultado.getAutorNombre()).isEqualTo("Carlos Ciclista");
        assertThat(resultado.getDistrito()).isEqualTo("MIRAFLORES");
        assertThat(resultado.getVotosRequeridos()).isEqualTo(3);
    }

    @Test
    @DisplayName("avanzar a CONFIRMADO cuando las confirmaciones alcanzan el umbral")
    void shouldAdvanceToConfirmedWhenVotesReachThreshold() {
        UUID id = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);
        existente.setVotosConfirmar(2);
        existente.setVotosRequeridos(3);
        existente.setEstado(EstadoIncidente.PENDIENTE);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incidente resultado = incidenteService.confirmarIncidente(id);

        assertThat(resultado.getVotosConfirmar()).isEqualTo(3);
        assertThat(resultado.getEstado()).isEqualTo(EstadoIncidente.CONFIRMADO);
    }

    @Test
    @DisplayName("el voto de un ciclista con reputación >= 20 vale doble (HU-12)")
    void shouldCountDoubleVoteForHighReputationCyclist() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);
        existente.setVotosConfirmar(1);
        existente.setVotosRequeridos(3);
        existente.setEstado(EstadoIncidente.PENDIENTE);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(servicioRegistro.obtenerPorId(usuarioId)).thenReturn(
                new RespuestaUsuario(usuarioId, "ana@correo.com", "Ana", "CICLISTA", "ACTIVO", 20));

        Incidente resultado = incidenteService.confirmarIncidente(id, usuarioId);

        assertThat(resultado.getVotosConfirmar()).isEqualTo(3);
        assertThat(resultado.getEstado()).isEqualTo(EstadoIncidente.CONFIRMADO);
    }

    @Test
    @DisplayName("marcar incidente como RESUELTO cuando se alcanzan 3 votos de resuelto")
    void shouldMarkIncidentAsResolvedWhenRequested() {
        UUID id = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);
        existente.setEstado(EstadoIncidente.CONFIRMADO);
        existente.setVotosRechazar(2);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incidente resultado = incidenteService.resolverIncidente(id);

        assertThat(resultado.getEstado()).isEqualTo(EstadoIncidente.RESUELTO);
        assertThat(resultado.getVotosRechazar()).isEqualTo(3);
    }

    @Test
    @DisplayName("lanzar RecursoNoEncontradoExcepcion cuando el incidente no existe")
    void shouldThrowNotFoundExceptionWhenIncidentDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(incidenteRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> incidenteService.confirmarIncidente(id))
                .isInstanceOf(RecursoNoEncontradoExcepcion.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    @DisplayName("al confirmar incidente se envían alertas por correo a usuarios con rutas cercanas (HU-17)")
    void shouldSendEmailAlertsToAffectedCyclistsWhenConfirmed() {
        UUID id = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);
        existente.setCategoria(CategoriaIncidente.OBRAS);
        existente.setUbicacionTexto("Av. Arequipa cdra 20");
        existente.setLatitud(-12.0850);
        existente.setLongitud(-77.0340);
        existente.setVotosConfirmar(2);
        existente.setVotosRequeridos(3);
        existente.setEstado(EstadoIncidente.PENDIENTE);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UUID ciclistaAfectado = UUID.randomUUID();
        when(servicioRutaGuardada.buscarUsuariosConRutaCercana(-12.0850, -77.0340, 500.0)).thenReturn(List.of(
                new UsuarioRutaAfectada(ciclistaAfectado, "juan@correo.com", "Juan", "Casa al Trabajo")));

        incidenteService.confirmarIncidente(id);

        verify(servicioCorreo).enviarAlertaIncidenteEnRuta(
                eq("juan@correo.com"), eq("Juan"), eq("Casa al Trabajo"),
                eq("OBRAS"), eq("Av. Arequipa cdra 20"));
    }

    @Test
    @DisplayName("rechazar voto duplicado de un usuario en el mismo incidente")
    void shouldRejectDuplicateVoteWhenConfirming() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);
        existente.setEstado(EstadoIncidente.PENDIENTE);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(incidenteVotoRepository.existsByIncidenteIdAndUsuarioId(id, usuarioId)).thenReturn(true);

        assertThatThrownBy(() -> incidenteService.confirmarIncidente(id, usuarioId))
                .isInstanceOf(ValorDuplicadoExcepcion.class)
                .hasMessageContaining("Ya has votado");
    }

    @Test
    @DisplayName("rechazar resolución duplicada de un usuario en el mismo incidente")
    void shouldRejectDuplicateVoteWhenResolving() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);
        existente.setEstado(EstadoIncidente.PENDIENTE);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(incidenteVotoRepository.existsByIncidenteIdAndUsuarioId(id, usuarioId)).thenReturn(true);

        assertThatThrownBy(() -> incidenteService.resolverIncidente(id, usuarioId))
                .isInstanceOf(ValorDuplicadoExcepcion.class)
                .hasMessageContaining("Ya has votado");
    }

    @Test
    @DisplayName("denunciar incidente inapropiado como falso o duplicado resultando en disputa por empate (HU-14)")
    void shouldReportInappropriateIncident() {
        UUID id = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);
        existente.setEstado(EstadoIncidente.CONFIRMADO);
        existente.setVotosConfirmar(3);
        existente.setDenunciasDuplicado(2);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UUID usuarioId = UUID.randomUUID();
        Incidente resultado = incidenteService.denunciarIncidente(id, usuarioId, "DUPLICADO", "Mismo reporte que otro");

        assertThat(resultado.getDenunciasDuplicado()).isEqualTo(3);
        assertThat(resultado.getEstado()).isEqualTo(EstadoIncidente.EN_DISPUTA);
        verify(denunciaRepository).save(any(IncidenteDenuncia.class));
    }

    @Test
    @DisplayName("listar incidentes cercanos a una ruta usando solo activos vigentes (HU-09)")
    void shouldFilterIncidentsNearRoute() {
        Incidente cercano = new Incidente();
        cercano.setId(UUID.randomUUID());
        cercano.setEstado(EstadoIncidente.PENDIENTE);
        cercano.setLatitud(-12.1200);
        cercano.setLongitud(-77.0300);
        cercano.setFechaCreacion(Instant.now());

        Incidente lejano = new Incidente();
        lejano.setId(UUID.randomUUID());
        lejano.setEstado(EstadoIncidente.PENDIENTE);
        lejano.setLatitud(-11.9500);
        lejano.setLongitud(-77.0600);
        lejano.setFechaCreacion(Instant.now());

        when(incidenteRepository.findActivosVigentes(any(), any())).thenReturn(List.of(cercano, lejano));

        List<double[]> rutaPuntos = List.of(
                new double[] { -12.1195, -77.0295 },
                new double[] { -12.1210, -77.0305 });

        List<Incidente> resultado = incidenteService.listarIncidentesCercanosARuta(rutaPuntos, 150.0);

        assertThat(resultado).containsExactly(cercano);
        verify(incidenteRepository).findActivosVigentes(any(), any());
    }

    @Test
    @DisplayName("no permitir que el mismo ciclista denuncie dos veces el mismo incidente (HU-14)")
    void shouldRejectDuplicateDenunciaFromSameCyclist() {
        UUID id = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        Incidente existente = new Incidente();
        existente.setId(id);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(denunciaRepository.existsByIncidenteIdAndUsuarioId(id, usuarioId)).thenReturn(true);

        assertThatThrownBy(() -> incidenteService.denunciarIncidente(id, usuarioId, "FALSO", "Duplicado"))
                .isInstanceOf(EntradaInvalidaExcepcion.class)
                .hasMessageContaining("Ya has enviado un reporte");
    }

    @Test
    @DisplayName("penalizar reputación del autor cuando el incidente alcanza 3 denuncias de falso (HU-14)")
    void shouldPenalizeAuthorReputationWhenIncidentResolvedByFalseReports() {
        UUID id = UUID.randomUUID();
        UUID autorId = UUID.randomUUID();
        UUID denunciante = UUID.randomUUID();

        Incidente incidente = new Incidente();
        incidente.setId(id);
        incidente.setUsuarioId(autorId);
        incidente.setDenunciasFalso(2);

        when(incidenteRepository.findById(id)).thenReturn(Optional.of(incidente));
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incidente resultado = incidenteService.denunciarIncidente(id, denunciante, "FALSO", "Es mentira");

        assertThat(resultado.getEstado()).isEqualTo(EstadoIncidente.INVALIDO);
        verify(servicioRegistro).sumarReputacion(autorId, -5);
    }

    @Test
    @DisplayName("rechazar el reporte 11 del mismo usuario en un día (HU-11)")
    void shouldRejectReportsBeyondDailyLimit() {
        UUID usuarioId = UUID.randomUUID();
        when(incidenteRepository.countByUsuarioIdAndFechaCreacionAfter(eq(usuarioId), any())).thenReturn(10L);

        assertThatThrownBy(() -> incidenteService.reportarIncidente(
                request("bache", -12.1050, -77.0315), "Carlos", usuarioId))
                .isInstanceOf(EntradaInvalidaExcepcion.class)
                .hasMessageContaining("límite de 10 reportes");
        verify(incidenteRepository, never()).save(any(Incidente.class));
    }

    @Test
    @DisplayName("rechazar duplicado de la misma categoría a menos de 50 m en 24 h (HU-11)")
    void shouldRejectDuplicateReportNearbyWithin24Hours() {
        UUID usuarioId = UUID.randomUUID();
        Incidente anterior = new Incidente();
        anterior.setLatitud(-12.1050);
        anterior.setLongitud(-77.0315);
        when(incidenteRepository.findByUsuarioIdAndCategoriaAndFechaCreacionAfter(
                eq(usuarioId), eq(CategoriaIncidente.BACHE), any())).thenReturn(List.of(anterior));

        assertThatThrownBy(() -> incidenteService.reportarIncidente(
                request("bache", -12.1051, -77.0315), "Carlos", usuarioId))
                .isInstanceOf(ValorDuplicadoExcepcion.class)
                .hasMessageContaining("duplicado");
    }

    @Test
    @DisplayName("permitir reporte de la misma categoría a más de 50 m (HU-11)")
    void shouldAllowReportFarAwayFromPreviousOne() {
        UUID usuarioId = UUID.randomUUID();
        Incidente anterior = new Incidente();
        anterior.setLatitud(-12.1050);
        anterior.setLongitud(-77.0315);
        when(incidenteRepository.findByUsuarioIdAndCategoriaAndFechaCreacionAfter(
                eq(usuarioId), eq(CategoriaIncidente.BACHE), any())).thenReturn(List.of(anterior));
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incidente guardado = incidenteService.reportarIncidente(
                request("bache", -12.1200, -77.0315), "Carlos", usuarioId);

        assertThat(guardado.getCategoria()).isEqualTo(CategoriaIncidente.BACHE);
    }

    @Test
    @DisplayName("rechazar categorías desactivadas desde el panel ADMIN")
    void shouldRejectInactiveCategory() {
        parametros.categoriaActiva = false;
        assertThatThrownBy(() -> incidenteService.reportarIncidente(
                request("bache", -12.1050, -77.0315), "Carlos"))
                .isInstanceOf(EntradaInvalidaExcepcion.class)
                .hasMessageContaining("no está activa");
    }

    @Test
    @DisplayName("subir foto opcional a Supabase y guardar solo la URL (HU-11)")
    void shouldUploadPhotoAndStoreOnlyItsUrl() {
        byte[] bytes = new byte[] { 1, 2, 3 };
        when(proveedorFotos.subirFoto(bytes, "bache.jpg", "image/jpeg"))
                .thenReturn("https://supabase.co/storage/v1/object/public/bicisafe-fotos/foto.jpg");
        when(incidenteRepository.save(any(Incidente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incidente guardado = incidenteService.reportarIncidente(
                request("bache", -12.1050, -77.0315), "Carlos", null,
                new FotoAdjunta(bytes, "bache.jpg", "image/jpeg"));

        assertThat(guardado.getFotoUrl())
                .isEqualTo("https://supabase.co/storage/v1/object/public/bicisafe-fotos/foto.jpg");
        verify(proveedorFotos).subirFoto(bytes, "bache.jpg", "image/jpeg");
    }

    @Test
    @DisplayName("pasar a CONFIRMADO cuando ambos superan 3 y las validaciones ganan")
    void shouldGoToConfirmadoWhenBothExceed3AndValidationsWin() {
        Incidente inc = new Incidente();
        inc.setVotosConfirmar(4);
        inc.setDenunciasFalso(3);
        inc.actualizarEstadoConsenso();
        assertThat(inc.getEstado()).isEqualTo(EstadoIncidente.CONFIRMADO);
    }

    @Test
    @DisplayName("pasar a INVALIDO cuando ambos superan 3 y las acusaciones ganan")
    void shouldGoToInvalidoWhenBothExceed3AndAccusationsWin() {
        Incidente inc = new Incidente();
        inc.setVotosConfirmar(3);
        inc.setDenunciasFalso(5);
        inc.actualizarEstadoConsenso();
        assertThat(inc.getEstado()).isEqualTo(EstadoIncidente.INVALIDO);
    }

    @Test
    @DisplayName("pasar a EN_DISPUTA cuando ambos superan 3 y están en empate")
    void shouldGoToEnDisputaWhenBothExceed3AndTied() {
        Incidente inc = new Incidente();
        inc.setVotosConfirmar(3);
        inc.setDenunciasFalso(3);
        inc.actualizarEstadoConsenso();
        assertThat(inc.getEstado()).isEqualTo(EstadoIncidente.EN_DISPUTA);
    }

    @Test
    @DisplayName("pasar a RESUELTO cuando se alcanzan 3 votos de resuelto")
    void shouldGoToResueltoWhenReaching3ResolvedVotes() {
        Incidente inc = new Incidente();
        inc.setVotosConfirmar(5);
        inc.setVotosRechazar(3);
        inc.actualizarEstadoConsenso();
        assertThat(inc.getEstado()).isEqualTo(EstadoIncidente.RESUELTO);
        assertThat(inc.estaActivo()).isFalse();
    }
}
