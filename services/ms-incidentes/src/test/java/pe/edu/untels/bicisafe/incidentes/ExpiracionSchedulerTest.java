package pe.edu.untels.bicisafe.incidentes;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import pe.edu.untels.bicisafe.incidentes.ParametrosFijos;
import pe.edu.untels.bicisafe.incidentes.domain.EstadoIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.Incidente;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteRepository;
import pe.edu.untels.bicisafe.incidentes.scheduler.ExpiracionScheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for the minute-by-minute expiration scheduler (HU-15). */
class ExpiracionSchedulerTest {

    private IncidenteRepository repositorio;
    private ParametrosFijos parametros;
    private ExpiracionScheduler scheduler;

    @BeforeEach
    void setUp() {
        repositorio = mock(IncidenteRepository.class);
        parametros = new ParametrosFijos();
        scheduler = new ExpiracionScheduler(repositorio, parametros);
    }

    private static Incidente incidente(EstadoIncidente estado, Instant expiration, Instant lastConfirmation) {
        Incidente incidente = new Incidente();
        incidente.setId(java.util.UUID.randomUUID());
        incidente.setEstado(estado);
        incidente.setFechaExpiracion(expiration);
        incidente.setFechaUltimaConfirmacion(lastConfirmation);
        return incidente;
    }

    @Test
    @DisplayName("expira un PENDIENTE cuya vigencia de 2 horas terminó")
    void shouldExpirePendingIncidentAfter2Hours() {
        Incidente vencido = incidente(EstadoIncidente.PENDIENTE,
                Instant.now().minus(1, ChronoUnit.MINUTES), Instant.now().minus(3, ChronoUnit.HOURS));
        Incidente vigente = incidente(EstadoIncidente.PENDIENTE,
                Instant.now().plus(2, ChronoUnit.HOURS), Instant.now());
        when(repositorio.findVencidosPorFecha(any(), any())).thenReturn(List.of(vencido));
        when(repositorio.findConfirmadosSinConfirmacionReciente(eq(EstadoIncidente.CONFIRMADO), any()))
                .thenReturn(List.of());

        scheduler.expirarIncidentesVencidos();

        assertThat(vencido.getEstado()).isEqualTo(EstadoIncidente.EXPIRADO);
        assertThat(vigente.getEstado()).isEqualTo(EstadoIncidente.PENDIENTE);
        verify(repositorio).save(vencido);
        verify(repositorio, never()).save(vigente);
    }

    @Test
    @DisplayName("no expira un CONFIRMADO si su última confirmación fue hace menos de 6 horas")
    void shouldKeepRecentlyConfirmedIncident() {
        Incidente confirmado = incidente(EstadoIncidente.CONFIRMADO,
                Instant.now().plus(5, ChronoUnit.HOURS), Instant.now().minus(30, ChronoUnit.MINUTES));
        when(repositorio.findVencidosPorFecha(any(), any())).thenReturn(List.of(confirmado));
        when(repositorio.findConfirmadosSinConfirmacionReciente(eq(EstadoIncidente.CONFIRMADO), any()))
                .thenReturn(List.of(confirmado));

        scheduler.expirarIncidentesVencidos();

        assertThat(confirmado.getEstado()).isEqualTo(EstadoIncidente.CONFIRMADO);
        verify(repositorio, never()).save(confirmado);
    }

    @Test
    @DisplayName("expira un CONFIRMADO cuando su última confirmación supera las 6 horas")
    void shouldExpireStaleConfirmedIncident() {
        Incidente confirmado = incidente(EstadoIncidente.CONFIRMADO,
                Instant.now().minus(1, ChronoUnit.MINUTES), Instant.now().minus(7, ChronoUnit.HOURS));
        when(repositorio.findVencidosPorFecha(any(), any())).thenReturn(List.of());
        when(repositorio.findConfirmadosSinConfirmacionReciente(eq(EstadoIncidente.CONFIRMADO), any()))
                .thenReturn(List.of(confirmado));

        scheduler.expirarIncidentesVencidos();

        assertThat(confirmado.getEstado()).isEqualTo(EstadoIncidente.EXPIRADO);
        verify(repositorio).save(confirmado);
    }

    @Test
    @DisplayName("usa los umbrales configurables del panel ADMIN (2 h y 6 h)")
    void shouldUseConfigurableThresholds() {
        parametros.horasSinConfirmar = 4;
        parametros.horasTrasConfirmacion = 8;
        when(repositorio.findVencidosPorFecha(any(), any())).thenReturn(List.of());
        when(repositorio.findConfirmadosSinConfirmacionReciente(any(), any())).thenReturn(List.of());

        scheduler.expirarIncidentesVencidos();

        ArgumentCaptor<Instant> pending = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> confirmed = ArgumentCaptor.forClass(Instant.class);
        verify(repositorio).findVencidosPorFecha(any(), pending.capture());
        verify(repositorio).findConfirmadosSinConfirmacionReciente(any(), confirmed.capture());
        Instant ahora = Instant.now();
        assertThat(pending.getValue()).isBefore(ahora.minus(3, ChronoUnit.HOURS));
        assertThat(confirmed.getValue()).isBefore(ahora.minus(7, ChronoUnit.HOURS));
    }

    @Test
    @DisplayName("no guarda nada si no hay incidentes vencidos")
    void shouldDoNothingWithoutCandidates() {
        when(repositorio.findVencidosPorFecha(any(), any())).thenReturn(List.of());
        when(repositorio.findConfirmadosSinConfirmacionReciente(any(), any())).thenReturn(List.of());

        scheduler.expirarIncidentesVencidos();

        verify(repositorio, never()).save(any(Incidente.class));
    }
}
